#!/bin/bash
/tmp/bin/dbup.sh
mysql -uroot -e "DROP DATABASE IF EXISTS clinic_db"
mysql -uroot < /tmp/shim/sql/schema.sql && mysql -uroot < /tmp/shim/sql/seed.sql
J=/usr/share/java
CP=/tmp/t5/cls:/tmp/shim/cls:/tmp/out3:/tmp/shim/res:$J/mariadb-java-client.jar
cd /tmp/t5 && timeout ${TIMEOUT:-170} java -Djdbc.drivers=TsqlShimDriver -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp $CP $1 2>/tmp/t5/stderr.txt
