use std::collections::HashMap;

use anyhow::Context;
use jni::{
    Env, EnvUnowned, jni_sig, jni_str,
    objects::{JClass, JValue},
    strings::JNIStr,
};

use crate::config::MergedAppConfig;

/// 根据合并配置 Hook android.os.Build 的静态字段。
pub fn hook_build_fields(
    env: &mut EnvUnowned,
    merged_config: &MergedAppConfig,
) -> anyhow::Result<()> {
    env.with_env(|jenv| -> Result<(), jni::errors::Error> {
        let build_class = jenv.find_class(jni_str!("android/os/Build"))?;

        if let Some(manufacturer) = &merged_config.manufacturer
            && !manufacturer.is_empty()
        {
            set_build_field(jenv, &build_class, jni_str!("MANUFACTURER"), manufacturer)
                .map_err(|_e| jni::errors::Error::JniCall(jni::errors::JniError::Unknown))?;
        }

        if let Some(brand) = &merged_config.brand
            && !brand.is_empty()
        {
            set_build_field(jenv, &build_class, jni_str!("BRAND"), brand)
                .map_err(|_e| jni::errors::Error::JniCall(jni::errors::JniError::Unknown))?;
        }

        if let Some(model) = &merged_config.model
            && !model.is_empty()
        {
            set_build_field(jenv, &build_class, jni_str!("MODEL"), model)
                .map_err(|_e| jni::errors::Error::JniCall(jni::errors::JniError::Unknown))?;
        }

        if let Some(device) = &merged_config.device
            && !device.is_empty()
        {
            set_build_field(jenv, &build_class, jni_str!("DEVICE"), device)
                .map_err(|_e| jni::errors::Error::JniCall(jni::errors::JniError::Unknown))?;
        }

        if let Some(product) = &merged_config.product
            && !product.is_empty()
        {
            set_build_field(jenv, &build_class, jni_str!("PRODUCT"), product)
                .map_err(|_e| jni::errors::Error::JniCall(jni::errors::JniError::Unknown))?;
        }

        // HARDWARE 字段
        if let Some(hardware) = &merged_config.hardware
            && !hardware.is_empty()
        {
            set_build_field(jenv, &build_class, jni_str!("HARDWARE"), hardware)
                .map_err(|_e| jni::errors::Error::JniCall(jni::errors::JniError::Unknown))?;
        }

        if let Some(fingerprint) = &merged_config.fingerprint
            && !fingerprint.is_empty()
        {
            set_build_field(jenv, &build_class, jni_str!("FINGERPRINT"), fingerprint)
                .map_err(|_e| jni::errors::Error::JniCall(jni::errors::JniError::Unknown))?;
        }

        if let Some(build_id) = &merged_config.build_id
            && !build_id.is_empty()
        {
            set_build_field(jenv, &build_class, jni_str!("ID"), build_id)
                .map_err(|_e| jni::errors::Error::JniCall(jni::errors::JniError::Unknown))?;
        }

        if let Some(custom_props) = &merged_config.custom_props {
            hook_custom_build_fields(jenv, &build_class, custom_props)?;
        }

        hook_version_fields(jenv, &build_class, merged_config)
            .map_err(|_e| jni::errors::Error::JniCall(jni::errors::JniError::Unknown))?;

        Ok(())
    })
    .resolve::<jni::errors::ThrowRuntimeExAndDefault>();
    Ok(())
}

fn hook_version_fields(
    env: &mut Env,
    _build_class: &JClass,
    merged_config: &MergedAppConfig,
) -> anyhow::Result<()> {
    let version_class = env
        .find_class(jni_str!("android/os/Build$VERSION"))
        .context("Failed to find Build.VERSION class")?;

    if let Some(android_version) = &merged_config.android_version
        && !android_version.is_empty()
    {
        set_build_field(env, &version_class, jni_str!("RELEASE"), android_version)?;
        try_set_optional_build_field(
            env,
            &version_class,
            jni_str!("RELEASE_OR_CODENAME"),
            android_version,
        )
        .map_err(|e| anyhow::anyhow!("Failed to set RELEASE_OR_CODENAME: {e}"))?;
    }

    if let Some(sdk_int) = merged_config.sdk_int {
        set_build_int_field(env, &version_class, jni_str!("SDK_INT"), sdk_int as i32)?;
        let sdk = sdk_int.to_string();
        try_set_optional_build_field(env, &version_class, jni_str!("SDK"), &sdk)
            .map_err(|e| anyhow::anyhow!("Failed to set VERSION.SDK: {e}"))?;
    }

    if let Some(custom_props) = &merged_config.custom_props {
        hook_custom_version_fields(env, &version_class, custom_props)
            .map_err(|e| anyhow::anyhow!("Failed to sync custom Build.VERSION fields: {e}"))?;
    }

    Ok(())
}

fn hook_custom_build_fields(
    env: &mut Env,
    build_class: &JClass,
    props: &HashMap<String, String>,
) -> Result<(), jni::errors::Error> {
    macro_rules! sync_string {
        ($field:literal, [$($key:literal),+ $(,)?]) => {
            if let Some(value) = first_custom_prop(props, &[$($key),+]) {
                try_set_optional_build_field(env, build_class, jni_str!($field), value)?;
            }
        };
    }

    sync_string!(
        "MANUFACTURER",
        [
            "ro.product.manufacturer",
            "ro.product.system.manufacturer",
            "ro.product.system_ext.manufacturer",
            "ro.product.product.manufacturer",
            "ro.product.vendor.manufacturer",
            "ro.product.odm.manufacturer",
            "ro.product.bootimage.manufacturer",
        ]
    );
    sync_string!(
        "BRAND",
        [
            "ro.product.brand",
            "ro.product.system.brand",
            "ro.product.system_ext.brand",
            "ro.product.product.brand",
            "ro.product.vendor.brand",
            "ro.product.odm.brand",
            "ro.product.bootimage.brand",
        ]
    );
    sync_string!(
        "MODEL",
        [
            "ro.product.model",
            "ro.product.system.model",
            "ro.product.system_ext.model",
            "ro.product.product.model",
            "ro.product.vendor.model",
            "ro.product.odm.model",
            "ro.product.bootimage.model",
        ]
    );
    sync_string!(
        "DEVICE",
        [
            "ro.product.device",
            "ro.product.system.device",
            "ro.product.system_ext.device",
            "ro.product.product.device",
            "ro.product.vendor.device",
            "ro.product.odm.device",
            "ro.product.bootimage.device",
        ]
    );
    sync_string!(
        "PRODUCT",
        [
            "ro.product.name",
            "ro.product.system.name",
            "ro.product.system_ext.name",
            "ro.product.product.name",
            "ro.product.vendor.name",
            "ro.product.odm.name",
            "ro.product.bootimage.name",
        ]
    );
    sync_string!("BOARD", ["ro.product.board"]);
    sync_string!("BOOTLOADER", ["ro.bootloader"]);
    sync_string!("HARDWARE", ["ro.hardware"]);
    sync_string!(
        "FINGERPRINT",
        [
            "ro.build.fingerprint",
            "ro.system.build.fingerprint",
            "ro.product.build.fingerprint",
            "ro.vendor.build.fingerprint",
            "ro.odm.build.fingerprint",
            "ro.bootimage.build.fingerprint",
        ]
    );
    sync_string!(
        "ID",
        [
            "ro.build.id",
            "ro.system.build.id",
            "ro.product.build.id",
            "ro.vendor.build.id",
            "ro.odm.build.id",
            "ro.bootimage.build.id",
        ]
    );
    sync_string!("DISPLAY", ["ro.build.display.id"]);
    sync_string!("HOST", ["ro.build.host"]);
    sync_string!("TAGS", ["ro.build.tags"]);
    sync_string!("TYPE", ["ro.build.type"]);
    sync_string!("USER", ["ro.build.user"]);
    sync_string!("SERIAL", ["ro.serialno"]);
    sync_string!("RADIO", ["gsm.version.baseband"]);
    sync_string!("SOC_MODEL", ["ro.soc.model"]);
    sync_string!("SOC_MANUFACTURER", ["ro.soc.manufacturer"]);
    sync_string!("SKU", ["ro.boot.hardware.sku"]);
    sync_string!("ODM_SKU", ["ro.boot.product.hardware.sku"]);

    if let Some(seconds) = first_custom_prop(props, &["ro.build.date.utc"])
        .and_then(|value| value.parse::<i64>().ok())
        .and_then(|value| value.checked_mul(1000))
    {
        try_set_optional_build_long_field(env, build_class, jni_str!("TIME"), seconds)?;
    }

    Ok(())
}

fn hook_custom_version_fields(
    env: &mut Env,
    version_class: &JClass,
    props: &HashMap<String, String>,
) -> Result<(), jni::errors::Error> {
    macro_rules! sync_string {
        ($field:literal, [$($key:literal),+ $(,)?]) => {
            if let Some(value) = first_custom_prop(props, &[$($key),+]) {
                try_set_optional_build_field(env, version_class, jni_str!($field), value)?;
            }
        };
    }
    macro_rules! sync_int {
        ($field:literal, [$($key:literal),+ $(,)?]) => {
            if let Some(value) = first_custom_prop(props, &[$($key),+])
                .and_then(|value| value.parse::<i32>().ok())
            {
                try_set_optional_build_int_field(env, version_class, jni_str!($field), value)?;
            }
        };
    }

    sync_string!("INCREMENTAL", ["ro.build.version.incremental"]);
    sync_string!("RELEASE", ["ro.build.version.release"]);
    sync_string!(
        "RELEASE_OR_CODENAME",
        ["ro.build.version.release_or_codename", "ro.build.version.release"]
    );
    sync_string!("BASE_OS", ["ro.build.version.base_os"]);
    sync_string!("SECURITY_PATCH", ["ro.build.version.security_patch"]);
    sync_string!("CODENAME", ["ro.build.version.codename"]);
    sync_string!("SDK", ["ro.build.version.sdk"]);
    sync_string!(
        "PREVIEW_SDK_FINGERPRINT",
        ["ro.build.version.preview_sdk_fingerprint"]
    );

    sync_int!("SDK_INT", ["ro.build.version.sdk"]);
    sync_int!("PREVIEW_SDK_INT", ["ro.build.version.preview_sdk"]);
    sync_int!(
        "MIN_SUPPORTED_TARGET_SDK_INT",
        ["ro.build.version.min_supported_target_sdk"]
    );
    sync_int!("DEVICE_INITIAL_SDK_INT", ["ro.product.first_api_level"]);

    Ok(())
}

fn first_custom_prop<'a>(
    props: &'a HashMap<String, String>,
    keys: &[&str],
) -> Option<&'a str> {
    for key in keys {
        if let Some(value) = props.get(*key) {
            return match value.as_str() {
                "__DELETE__" => None,
                "__EMPTY__" => Some(""),
                value => Some(value),
            };
        }
    }
    None
}

fn set_build_field(
    env: &mut Env,
    build_class: &JClass,
    field_name: &JNIStr,
    value: &str,
) -> anyhow::Result<()> {
    let _field_id = env
        .get_static_field_id(build_class, field_name, jni_sig!("Ljava/lang/String;"))
        .with_context(|| "Failed to get field ID".to_string())?;

    let new_value = env
        .new_string(value)
        .with_context(|| format!("Failed to create string for {value}"))?;

    env.set_static_field(
        build_class,
        field_name,
        jni_sig!("Ljava/lang/String;"),
        JValue::Object(&new_value),
    )
    .with_context(|| "Failed to set field".to_string())?;

    Ok(())
}

fn set_build_int_field(
    env: &mut Env,
    build_class: &JClass,
    field_name: &JNIStr,
    value: i32,
) -> anyhow::Result<()> {
    let _field_id = env
        .get_static_field_id(build_class, field_name, jni_sig!("I"))
        .with_context(|| "Failed to get field ID".to_string())?;

    env.set_static_field(build_class, field_name, jni_sig!("I"), JValue::Int(value))
        .with_context(|| "Failed to set field".to_string())?;

    Ok(())
}

fn try_set_optional_build_field(
    env: &mut Env,
    build_class: &JClass,
    field_name: &JNIStr,
    value: &str,
) -> Result<bool, jni::errors::Error> {
    if env
        .get_static_field_id(build_class, field_name, jni_sig!("Ljava/lang/String;"))
        .is_err()
    {
        if env.exception_check() {
            env.exception_clear();
        }
        return Ok(false);
    }

    let new_value = env.new_string(value)?;
    env.set_static_field(
        build_class,
        field_name,
        jni_sig!("Ljava/lang/String;"),
        JValue::Object(&new_value),
    )?;
    Ok(true)
}

fn try_set_optional_build_int_field(
    env: &mut Env,
    build_class: &JClass,
    field_name: &JNIStr,
    value: i32,
) -> Result<bool, jni::errors::Error> {
    if env
        .get_static_field_id(build_class, field_name, jni_sig!("I"))
        .is_err()
    {
        if env.exception_check() {
            env.exception_clear();
        }
        return Ok(false);
    }

    env.set_static_field(build_class, field_name, jni_sig!("I"), JValue::Int(value))?;
    Ok(true)
}

fn try_set_optional_build_long_field(
    env: &mut Env,
    build_class: &JClass,
    field_name: &JNIStr,
    value: i64,
) -> Result<bool, jni::errors::Error> {
    if env
        .get_static_field_id(build_class, field_name, jni_sig!("J"))
        .is_err()
    {
        if env.exception_check() {
            env.exception_clear();
        }
        return Ok(false);
    }

    env.set_static_field(build_class, field_name, jni_sig!("J"), JValue::Long(value))?;
    Ok(true)
}
