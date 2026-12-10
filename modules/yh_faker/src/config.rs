use std::collections::HashMap;

use anyhow::Result;
use serde::Deserialize;

fn default_true() -> bool {
    true
}

/// `ro.product.*` 会按属性来源顺序读取不同分区的副本。模板字段必须同步这些副本，
/// 否则检测程序可以从另一个分区读回真机值。
const PRODUCT_PARTITION_PREFIXES: &[&str] = &[
    "odm",
    "vendor",
    "system",
    "system_ext",
    "product",
    "bootimage",
];

/// 新版 Android 还会为动态内核模块分区导出独立构建信息。
const BUILD_PARTITION_PREFIXES: &[&str] = &[
    "system",
    "system_ext",
    "product",
    "vendor",
    "odm",
    "bootimage",
    "system_dlkm",
    "vendor_dlkm",
    "odm_dlkm",
];

#[derive(Debug, Clone)]
struct FingerprintParts {
    brand: String,
    product: String,
    device: String,
    release: String,
    build_id: String,
    incremental: String,
    build_type: String,
    tags: String,
}

impl FingerprintParts {
    /// Android 指纹格式：
    /// brand/product/device:release/id/incremental:type/tags
    fn parse(fingerprint: &str) -> Option<Self> {
        let (identity, build) = fingerprint.split_once(':')?;
        let (version, variant) = build.split_once(':')?;

        let mut identity_parts = identity.split('/');
        let brand = identity_parts.next()?;
        let product = identity_parts.next()?;
        let device = identity_parts.next()?;
        if identity_parts.next().is_some() {
            return None;
        }

        let mut version_parts = version.split('/');
        let release = version_parts.next()?;
        let build_id = version_parts.next()?;
        let incremental = version_parts.next()?;
        if version_parts.next().is_some() {
            return None;
        }

        let mut variant_parts = variant.split('/');
        let build_type = variant_parts.next()?;
        let tags = variant_parts.next()?;
        if variant_parts.next().is_some()
            || [
                brand,
                product,
                device,
                release,
                build_id,
                incremental,
                build_type,
                tags,
            ]
            .iter()
            .any(|part| part.is_empty())
        {
            return None;
        }

        Some(Self {
            brand: brand.to_string(),
            product: product.to_string(),
            device: device.to_string(),
            release: release.to_string(),
            build_id: build_id.to_string(),
            incremental: incremental.to_string(),
            build_type: build_type.to_string(),
            tags: tags.to_string(),
        })
    }
}

fn has_profile_value(value: &Option<String>) -> bool {
    value.as_ref().is_some_and(|value| !value.is_empty())
}

fn fill_profile_default(target: &mut Option<String>, value: impl Into<String>) {
    if !has_profile_value(target) {
        *target = Some(value.into());
    }
}

fn insert_product_family(map: &mut HashMap<String, String>, suffix: &str, value: &str) {
    map.insert(format!("ro.product.{suffix}"), value.to_string());
    for partition in PRODUCT_PARTITION_PREFIXES {
        map.insert(
            format!("ro.product.{partition}.{suffix}"),
            value.to_string(),
        );
    }
}

fn insert_build_family(map: &mut HashMap<String, String>, suffix: &str, value: &str) {
    map.insert(format!("ro.build.{suffix}"), value.to_string());
    for partition in BUILD_PARTITION_PREFIXES {
        map.insert(
            format!("ro.{partition}.build.{suffix}"),
            value.to_string(),
        );
    }
}

fn expand_known_custom_property(
    map: &mut HashMap<String, String>,
    key: &str,
    value: &str,
) {
    match key {
        "ro.product.manufacturer" => insert_product_family(map, "manufacturer", value),
        "ro.product.brand" => insert_product_family(map, "brand", value),
        "ro.product.model" => insert_product_family(map, "model", value),
        "ro.product.name" => insert_product_family(map, "name", value),
        "ro.product.device" => insert_product_family(map, "device", value),
        "ro.product.marketname" => insert_product_family(map, "marketname", value),
        "ro.build.fingerprint" => insert_build_family(map, "fingerprint", value),
        "ro.build.id" => insert_build_family(map, "id", value),
        "ro.build.version.release" => insert_build_family(map, "version.release", value),
        "ro.build.version.sdk" => insert_build_family(map, "version.sdk", value),
        "ro.build.version.incremental" => {
            insert_build_family(map, "version.incremental", value)
        }
        "ro.build.type" => insert_build_family(map, "type", value),
        "ro.build.tags" => insert_build_family(map, "tags", value),
        _ => {}
    }
}

/// 机型模板
#[derive(Debug, Clone, Deserialize)]
pub struct DeviceTemplate {
    /// 包名列表
    #[serde(default)]
    pub packages: Vec<String>,
    /// 设备信息
    #[serde(default)]
    pub manufacturer: Option<String>,
    #[serde(default)]
    pub brand: Option<String>,
    #[serde(default)]
    pub marketname: Option<String>,
    #[serde(default)]
    pub model: Option<String>,
    #[serde(default)]
    pub name: Option<String>,
    #[serde(default)]
    pub device: Option<String>,
    #[serde(default)]
    pub product: Option<String>,
    #[serde(default)]
    pub hardware: Option<String>,
    /// GPU 伪装：显卡厂商（GL_VENDOR）
    #[serde(default)]
    pub gpu_vendor: Option<String>,
    /// GPU 伪装：显卡型号（GL_RENDERER）
    #[serde(default)]
    pub gpu_renderer: Option<String>,
    /// GPU 伪装：GL_VERSION 字符串
    #[serde(default)]
    pub gpu_version: Option<String>,
    #[serde(default)]
    pub fingerprint: Option<String>,
    #[serde(default)]
    pub build_id: Option<String>,
    #[serde(default)]
    pub characteristics: Option<String>,
    /// Android 版本伪装（如 "15", "14"）
    #[serde(default)]
    pub android_version: Option<String>,
    /// SDK 版本伪装（如 35, 34）
    #[serde(default)]
    pub sdk_int: Option<u32>,
    /// 自定义属性映射表
    #[serde(default)]
    pub custom_props: Option<HashMap<String, String>>,
    /// 要从 /proc/self/maps 中清除的属性映射模式列表（默认继承全局设置）
    #[serde(default)]
    pub hide_maps: Option<Vec<String>>,
}

#[derive(Debug, Clone, Deserialize)]
pub struct AppConfig {
    pub package: String,
    /// 直接指定设备信息
    #[serde(default)]
    pub manufacturer: Option<String>,
    #[serde(default)]
    pub brand: Option<String>,
    #[serde(default)]
    pub marketname: Option<String>,
    #[serde(default)]
    pub model: Option<String>,
    #[serde(default)]
    pub name: Option<String>,
    #[serde(default)]
    pub device: Option<String>,
    #[serde(default)]
    pub product: Option<String>,
    #[serde(default)]
    pub hardware: Option<String>,
    /// GPU 伪装：显卡厂商（GL_VENDOR）
    #[serde(default)]
    pub gpu_vendor: Option<String>,
    /// GPU 伪装：显卡型号（GL_RENDERER）
    #[serde(default)]
    pub gpu_renderer: Option<String>,
    /// GPU 伪装：GL_VERSION 字符串
    #[serde(default)]
    pub gpu_version: Option<String>,
    #[serde(default)]
    pub fingerprint: Option<String>,
    #[serde(default)]
    pub build_id: Option<String>,
    #[serde(default)]
    pub characteristics: Option<String>,
    /// Android 版本伪装（如 "15", "14"）
    #[serde(default)]
    pub android_version: Option<String>,
    /// SDK 版本伪装（如 35, 34）
    #[serde(default)]
    pub sdk_int: Option<u32>,
    /// 自定义属性映射表
    #[serde(default)]
    pub custom_props: Option<HashMap<String, String>>,
    /// 要从 /proc/self/maps 中清除的属性映射模式列表（默认继承全局设置）
    #[serde(default)]
    pub hide_maps: Option<Vec<String>>,
}

#[derive(Debug, Deserialize)]
pub struct Config {
    /// 是否为严格 COW 应用代理 getprop 子进程，使 exec 后属性视图保持一致
    #[serde(default = "default_true")]
    pub default_subprocess_prop_bridge: bool,
    /// 是否让所有机型伪装应用跳过 COW，由 companion 统一处理属性
    #[serde(default)]
    pub default_companion_resetprop: bool,
    /// 是否启用调试日志（默认关闭以提高隐蔽性）
    #[serde(default)]
    pub debug: bool,
    /// 机型设备模板定义
    #[serde(default)]
    pub templates: HashMap<String, DeviceTemplate>,
    /// 应用配置
    #[serde(default)]
    pub apps: Vec<AppConfig>,
    /// 要从 /proc/self/maps 中清除的属性映射模式列表（默认不启用）
    #[serde(default)]
    pub default_hide_maps: Vec<String>,
}

impl Config {
    /// 在完整 JSON 解析前做保守的包名预筛选。Android 包名只包含 ASCII
    /// 字母、数字、点和下划线，WebUI 会直接写成 JSON 字符串。只要配置中
    /// 存在任何转义符就回退完整解析，确保转义形式不会产生假阴性。
    ///
    /// 返回 true 只表示“可能配置”，允许假阳性；返回 false 才可安全跳过。
    pub fn may_target_package(content: &str, package_name: &str) -> bool {
        if package_name.is_empty()
            || !package_name.bytes().all(|byte| {
                byte.is_ascii_alphanumeric()
                    || byte == b'.'
                    || byte == b'_'
            })
            || content.as_bytes().contains(&b'\\')
        {
            return true;
        }

        let quoted_package = format!("\"{package_name}\"");
        content.contains(&quoted_package)
    }

    pub fn from_json(content: &str) -> Result<Self> {
        Ok(serde_json::from_str(content)?)
    }

    /// 查找包名对应的应用配置（优先）或模板配置
    pub fn get_app_config(&self, package_name: &str) -> Option<&AppConfig> {
        self.apps.iter().find(|app| app.package == package_name)
    }

    /// 查找包名对应的模板（从模板的 packages 列表中查找）
    pub fn find_template_for_package(&self, package_name: &str) -> Option<&DeviceTemplate> {
        self.templates
            .values()
            .find(|template| template.packages.iter().any(|pkg| pkg == package_name))
    }

    /// 获取应用的最终配置（优先查找直接配置，其次查找模板的 packages 列表）
    pub fn get_merged_config(&self, package_name: &str) -> Option<MergedAppConfig> {
        // 优先查找直接配置的应用
        if let Some(app) = self.get_app_config(package_name) {
            let mut merged = MergedAppConfig {
                manufacturer: app.manufacturer.clone(),
                brand: app.brand.clone(),
                marketname: app.marketname.clone(),
                model: app.model.clone(),
                name: app.name.clone(),
                device: app.device.clone(),
                product: app.product.clone(),
                hardware: app.hardware.clone(),
                gpu_vendor: app.gpu_vendor.clone(),
                gpu_renderer: app.gpu_renderer.clone(),
                gpu_version: app.gpu_version.clone(),
                fingerprint: app.fingerprint.clone(),
                build_id: app.build_id.clone(),
                characteristics: app.characteristics.clone(),
                android_version: app.android_version.clone(),
                sdk_int: app.sdk_int,
                custom_props: app.custom_props.clone(),
                subprocess_prop_bridge: self.default_subprocess_prop_bridge,
                hide_maps: app
                    .hide_maps
                    .clone()
                    .unwrap_or_else(|| self.default_hide_maps.clone()),
                companion_resetprop: self.default_companion_resetprop,
            };
            merged.complete_device_profile();
            return Some(merged);
        }

        // 如果没有直接配置，查找模板的 packages 列表
        if let Some(template) = self.find_template_for_package(package_name) {
            let mut merged = MergedAppConfig {
                manufacturer: template.manufacturer.clone(),
                brand: template.brand.clone(),
                marketname: template.marketname.clone(),
                model: template.model.clone(),
                name: template.name.clone(),
                device: template.device.clone(),
                product: template.product.clone(),
                hardware: template.hardware.clone(),
                gpu_vendor: template.gpu_vendor.clone(),
                gpu_renderer: template.gpu_renderer.clone(),
                gpu_version: template.gpu_version.clone(),
                fingerprint: template.fingerprint.clone(),
                build_id: template.build_id.clone(),
                characteristics: template.characteristics.clone(),
                android_version: template.android_version.clone(),
                sdk_int: template.sdk_int,
                custom_props: template.custom_props.clone(),
                subprocess_prop_bridge: self.default_subprocess_prop_bridge,
                hide_maps: template
                    .hide_maps
                    .clone()
                    .unwrap_or_else(|| self.default_hide_maps.clone()),
                companion_resetprop: self.default_companion_resetprop,
            };
            merged.complete_device_profile();
            return Some(merged);
        }

        None
    }

    /// 构建合并配置的系统属性映射
    /// 空字符串会被忽略，不会添加到映射中
    /// __DELETE__ 标记的属性会被记录到 delete_props 中
    pub fn build_merged_property_map(merged: &MergedAppConfig) -> HashMap<String, String> {
        let mut map = HashMap::new();

        if let Some(manufacturer) = &merged.manufacturer
            && !manufacturer.is_empty()
        {
            insert_product_family(&mut map, "manufacturer", manufacturer);
        }
        if let Some(brand) = &merged.brand
            && !brand.is_empty()
        {
            insert_product_family(&mut map, "brand", brand);
        }
        if let Some(marketname) = &merged.marketname
            && !marketname.is_empty()
        {
            insert_product_family(&mut map, "marketname", marketname);
            // OnePlus/OPPO 设备读 ro.vendor.oplus.market.name 而非 ro.product.marketname
            map.insert(
                "ro.vendor.oplus.market.name".to_string(),
                marketname.clone(),
            );
        }
        if let Some(model) = &merged.model
            && !model.is_empty()
        {
            insert_product_family(&mut map, "model", model);
        }

        // Android Build.PRODUCT 的来源是 ro.product.name。模板中的 product 是产品代号，
        // name 仅作为旧配置兼容回退，避免“产品代号”只改 Java 字段却不改系统属性。
        if let Some(product) = merged
            .product
            .as_ref()
            .filter(|value| !value.is_empty())
            .or_else(|| merged.name.as_ref().filter(|value| !value.is_empty()))
        {
            insert_product_family(&mut map, "name", product);
            map.insert("ro.build.product".to_string(), product.clone());
        }

        if let Some(device) = &merged.device
            && !device.is_empty()
        {
            insert_product_family(&mut map, "device", device);
        }

        if let Some(hardware) = &merged.hardware
            && !hardware.is_empty()
        {
            map.insert("ro.hardware".to_string(), hardware.clone());
        }

        if let Some(fingerprint) = &merged.fingerprint
            && !fingerprint.is_empty()
        {
            insert_build_family(&mut map, "fingerprint", fingerprint);
        }

        if let Some(build_id) = &merged.build_id
            && !build_id.is_empty()
        {
            insert_build_family(&mut map, "id", build_id);
        }

        if let Some(characteristics) = &merged.characteristics
            && !characteristics.is_empty()
        {
            map.insert(
                "ro.build.characteristics".to_string(),
                characteristics.clone(),
            );
        }

        // Android 版本伪装属性
        if let Some(android_version) = &merged.android_version
            && !android_version.is_empty()
        {
            insert_build_family(&mut map, "version.release", android_version);
        }

        if let Some(sdk_int) = merged.sdk_int {
            let sdk_str = sdk_int.to_string();
            insert_build_family(&mut map, "version.sdk", &sdk_str);
        }

        // 通用自定义属性也先自动展开已知属性族；随后精确 key 覆盖仍具有最高优先级。
        if let Some(custom_props) = &merged.custom_props {
            for (key, value) in custom_props {
                if value == "__DELETE__" {
                    continue;
                }
                let final_value = if value == "__EMPTY__" { "" } else { value };
                expand_known_custom_property(&mut map, key, final_value);
            }
            for (key, value) in custom_props {
                if value == "__DELETE__" {
                    continue;
                }
                let final_value = if value == "__EMPTY__" {
                    "".to_string()
                } else {
                    value.clone()
                };
                map.insert(key.clone(), final_value);
            }
        }

        map
    }

    /// 构建需要删除的属性列表（用于 companion 模式）
    pub fn build_delete_props_list(merged: &MergedAppConfig) -> Vec<String> {
        let mut delete_props = Vec::new();

        if merged.brand.as_ref().is_some_and(|s| s == "__DELETE__") {
            delete_props.push("ro.product.brand".to_string());
        }
        if merged
            .manufacturer
            .as_ref()
            .is_some_and(|s| s == "__DELETE__")
        {
            delete_props.push("ro.product.manufacturer".to_string());
        }
        if merged.model.as_ref().is_some_and(|s| s == "__DELETE__") {
            delete_props.push("ro.product.model".to_string());
        }
        if merged.name.as_ref().is_some_and(|s| s == "__DELETE__") {
            delete_props.push("ro.product.name".to_string());
        }
        if merged.device.as_ref().is_some_and(|s| s == "__DELETE__") {
            delete_props.push("ro.product.device".to_string());
        }
        if merged
            .marketname
            .as_ref()
            .is_some_and(|s| s == "__DELETE__")
        {
            delete_props.push("ro.product.marketname".to_string());
        }
        if merged
            .fingerprint
            .as_ref()
            .is_some_and(|s| s == "__DELETE__")
        {
            delete_props.push("ro.build.fingerprint".to_string());
        }
        if merged.build_id.as_ref().is_some_and(|s| s == "__DELETE__") {
            delete_props.push("ro.build.id".to_string());
            delete_props.push("ro.system.build.id".to_string());
            delete_props.push("ro.vendor.build.id".to_string());
            delete_props.push("ro.product.build.id".to_string());
        }
        if merged
            .characteristics
            .as_ref()
            .is_some_and(|s| s == "__DELETE__")
        {
            delete_props.push("ro.build.characteristics".to_string());
        }
        if merged.hardware.as_ref().is_some_and(|s| s == "__DELETE__") {
            delete_props.push("ro.hardware".to_string());
        }

        if let Some(custom_props) = &merged.custom_props {
            for (key, value) in custom_props {
                if value == "__DELETE__" {
                    delete_props.push(key.clone());
                }
            }
        }

        delete_props
    }
}

/// 合并后的应用配置（模板 + 直接配置）
#[derive(Debug, Clone)]
pub struct MergedAppConfig {
    pub manufacturer: Option<String>,
    pub brand: Option<String>,
    pub marketname: Option<String>,
    pub model: Option<String>,
    pub name: Option<String>,
    pub device: Option<String>,
    pub product: Option<String>,
    pub hardware: Option<String>,
    pub gpu_vendor: Option<String>,
    pub gpu_renderer: Option<String>,
    pub gpu_version: Option<String>,
    pub fingerprint: Option<String>,
    pub build_id: Option<String>,
    pub characteristics: Option<String>,
    pub android_version: Option<String>,
    pub sdk_int: Option<u32>,
    pub custom_props: Option<HashMap<String, String>>,
    /// 是否让目标应用启动的 getprop 保持与严格 COW 一致
    pub subprocess_prop_bridge: bool,
    /// 要从 /proc/self/maps 中清除的属性映射模式列表
    pub hide_maps: Vec<String>,
    /// 是否跳过 COW，所有属性走 companion resetprop（默认 false）
    pub companion_resetprop: bool,
}

impl MergedAppConfig {
    /// 用构建指纹补齐模板中没有重复填写的标准字段，并同步指纹内携带的构建信息。
    ///
    /// 显式模板字段始终优先；指纹只负责补空，不会覆盖用户主动设置的品牌、设备代号等。
    fn complete_device_profile(&mut self) {
        let parsed = self
            .fingerprint
            .as_deref()
            .and_then(FingerprintParts::parse);

        if let Some(parts) = &parsed {
            fill_profile_default(&mut self.brand, parts.brand.clone());
            fill_profile_default(&mut self.product, parts.product.clone());
            fill_profile_default(&mut self.device, parts.device.clone());
            fill_profile_default(&mut self.android_version, parts.release.clone());
            fill_profile_default(&mut self.build_id, parts.build_id.clone());
        }

        // 旧模板可能只保存了 name，或只保存了 product；两者都应得到一致的
        // Build.PRODUCT / ro.product.name 结果。
        if !has_profile_value(&self.product)
            && let Some(name) = self.name.as_ref().filter(|value| !value.is_empty())
        {
            self.product = Some(name.clone());
        }
        if !has_profile_value(&self.name)
            && let Some(product) = self.product.as_ref().filter(|value| !value.is_empty())
        {
            self.name = Some(product.clone());
        }
        if !has_profile_value(&self.device)
            && let Some(product) = self.product.as_ref().filter(|value| !value.is_empty())
        {
            self.device = Some(product.clone());
        }

        if let Some(parts) = parsed {
            let props = self.custom_props.get_or_insert_with(HashMap::new);
            props
                .entry("ro.build.version.incremental".to_string())
                .or_insert(parts.incremental);
            props
                .entry("ro.build.type".to_string())
                .or_insert(parts.build_type);
            props
                .entry("ro.build.tags".to_string())
                .or_insert(parts.tags);
        }
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    fn test_config(fingerprint: &str) -> Config {
        Config::from_json(&format!(
            r#"{{
                "templates": {{
                    "target": {{
                        "packages": ["com.example.target"],
                        "manufacturer": "OnePlus",
                        "model": "PLK110",
                        "fingerprint": "{fingerprint}"
                    }}
                }},
                "apps": []
            }}"#
        ))
        .expect("test config must parse")
    }

    #[test]
    fn conservative_package_prefilter_never_guesses_escaped_json() {
        let content = r#"{
            "debug": true,
            "apps": [
                {"package": "com.example.direct", "custom_props": {"ro.test": "value"}}
            ],
            "templates": {
                "phone": {
                    "packages": ["com.example.template"],
                    "fingerprint": "brand/product/device:16/id/inc:user/release-keys"
                }
            }
        }"#;

        assert!(Config::may_target_package(content, "com.example.direct"));
        assert!(Config::may_target_package(
            content,
            "com.example.template"
        ));
        assert!(!Config::may_target_package(
            content,
            "com.example.unrelated"
        ));
        assert!(Config::may_target_package(
            r#"{"apps":[{"package":"com\u002eexample.target"}]}"#,
            "com.example.unrelated"
        ));
    }

    #[test]
    fn fingerprint_completes_profile_and_all_partition_families() {
        let fingerprint =
            "OnePlus/PLK110/PLK110:16/AP3A.240617.008/V.10eb425:user/release-keys";
        let config = test_config(fingerprint);
        let merged = config
            .get_merged_config("com.example.target")
            .expect("template should match package");
        let props = Config::build_merged_property_map(&merged);

        assert_eq!(merged.brand.as_deref(), Some("OnePlus"));
        assert_eq!(merged.product.as_deref(), Some("PLK110"));
        assert_eq!(merged.name.as_deref(), Some("PLK110"));
        assert_eq!(merged.device.as_deref(), Some("PLK110"));
        assert_eq!(merged.android_version.as_deref(), Some("16"));
        assert_eq!(merged.build_id.as_deref(), Some("AP3A.240617.008"));

        for key in [
            "ro.product.device",
            "ro.product.bootimage.device",
            "ro.product.odm.device",
            "ro.product.vendor.device",
            "ro.product.name",
            "ro.product.product.name",
        ] {
            assert_eq!(props.get(key).map(String::as_str), Some("PLK110"), "{key}");
        }

        for key in [
            "ro.build.fingerprint",
            "ro.system.build.fingerprint",
            "ro.system_ext.build.fingerprint",
            "ro.product.build.fingerprint",
            "ro.vendor.build.fingerprint",
            "ro.odm.build.fingerprint",
            "ro.bootimage.build.fingerprint",
            "ro.system_dlkm.build.fingerprint",
            "ro.vendor_dlkm.build.fingerprint",
            "ro.odm_dlkm.build.fingerprint",
        ] {
            assert_eq!(
                props.get(key).map(String::as_str),
                Some(fingerprint),
                "{key}"
            );
        }

        assert_eq!(
            props
                .get("ro.vendor.build.version.incremental")
                .map(String::as_str),
            Some("V.10eb425")
        );
        assert_eq!(
            props.get("ro.odm.build.type").map(String::as_str),
            Some("user")
        );
        assert_eq!(
            props.get("ro.product.build.tags").map(String::as_str),
            Some("release-keys")
        );
    }

    #[test]
    fn explicit_template_values_override_fingerprint_defaults() {
        let mut config = test_config(
            "OnePlus/PLK110/PLK110:16/AP3A.240617.008/V.10eb425:user/release-keys",
        );
        let template = config.templates.get_mut("target").unwrap();
        template.brand = Some("ExplicitBrand".to_string());
        template.device = Some("explicit_device".to_string());

        let merged = config.get_merged_config("com.example.target").unwrap();
        let props = Config::build_merged_property_map(&merged);
        assert_eq!(props.get("ro.product.brand").unwrap(), "ExplicitBrand");
        assert_eq!(
            props.get("ro.product.vendor.device").unwrap(),
            "explicit_device"
        );
    }
}
