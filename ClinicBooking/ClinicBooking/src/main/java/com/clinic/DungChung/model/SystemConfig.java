package com.clinic.DungChung.model;

/**
 * Model ánh xạ bảng SYSTEM_CONFIG.
 */
public class SystemConfig {

    /** Cột config_id */
    private int configId;
    /** Cột config_key */
    private String configKey;
    /** Cột config_value */
    private String configValue;
    /** Cột description */
    private String description;

    public SystemConfig() {
    }

    public int getConfigId() {
        return configId;
    }

    public void setConfigId(int configId) {
        this.configId = configId;
    }

    public String getConfigKey() {
        return configKey;
    }

    public void setConfigKey(String configKey) {
        this.configKey = configKey;
    }

    public String getConfigValue() {
        return configValue;
    }

    public void setConfigValue(String configValue) {
        this.configValue = configValue;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "SystemConfig{" +
                "configId=" + configId +
                ", configKey='" + configKey + "'" +
                ", configValue='" + configValue + "'" +
                ", description='" + description + "'" +
                "}";
    }
}
