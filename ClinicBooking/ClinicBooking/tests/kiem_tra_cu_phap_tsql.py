import re, sys, glob, os
import sqlglot
from sqlglot.errors import ParseError, TokenError

def check(sql, label, errs):
    try:
        sqlglot.parse(sql, read='tsql')
        return True
    except (ParseError, TokenError) as e:
        errs.append((label, str(e)[:160].replace('\n',' '), sql[:110].replace('\n',' ')))
        return False

# ---- 1) script .sql: tách theo GO
errs=[]; n=0
for f in sorted(glob.glob('sql/*.sql')):
    txt=open(f,encoding='utf-8-sig').read()
    txt=re.sub(r'/\*.*?\*/','',txt,flags=re.S)
    batches=re.split(r'^\s*GO\s*$',txt,flags=re.M|re.I)
    for i,b in enumerate(batches):
        if not b.strip(): continue
        n+=1
        check(b, '%s batch %d'%(os.path.basename(f),i), errs)
print('SCRIPT batches: %d, lỗi phân tích: %d'%(n,len(errs)))
for e in errs: print('  ',e)

# ---- 2) câu SQL trong Java: nối các chuỗi literal liền kề bằng dấu +
lit=re.compile(r'"((?:[^"\\]|\\.)*)"')
errs2=[]; total=0
for f in sorted(glob.glob('src/main/java/**/*.java',recursive=True)):
    src=open(f,encoding='utf-8-sig').read()
    # bỏ comment
    src=re.sub(r'/\*.*?\*/','',src,flags=re.S); src=re.sub(r'(?m)^\s*//.*$','',src)
    # tìm chuỗi các literal nối bằng +
    for m in re.finditer(r'"(?:[^"\\]|\\.)*"(?:\s*\+\s*(?:"(?:[^"\\]|\\.)*"|[A-Za-z_][A-Za-z0-9_\.\(\)]*|\([^()]*\)))*',src):
        chunk=m.group(0)
        parts=[]
        for t in re.finditer(r'"((?:[^"\\]|\\.)*)"|([A-Za-z_][A-Za-z0-9_\.\(\)]*)|(\([^()]*\))',chunk):
            if t.group(1) is not None: parts.append(t.group(1).replace('\\"','"'))
            else: parts.append(' @v ')   # biểu thức Java chèn vào SQL
        sql=''.join(parts)
        if not re.match(r'\s*(SELECT|INSERT|UPDATE|DELETE)\b',sql,re.I): continue
        total+=1
        s2=sql.replace('@v','1')
        check(s2, os.path.relpath(f,'src/main/java/com/clinic'), errs2)
print('JAVA SQL: %d câu, lỗi phân tích: %d'%(total,len(errs2)))
for e in errs2: print('  ',e)
