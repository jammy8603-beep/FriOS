PRODUCT_BRAND := FriOS
PRODUCT_MANUFACTURER := FriOS Project
PRODUCT_MODEL := FriOS Reference Device

$(call inherit-product, $(SRC_TARGET_DIR)/product/core_64_bit_only.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/full_base_telephony.mk)

PRODUCT_PACKAGES_DEL += \
    Launcher3 \
    Launcher3QuickStep \
    SystemUI \
    Browser2

PRODUCT_PACKAGES += \
    FriSystemUI \
    FriLauncher \
    FriStore \
    FriBrowser \
    FriSettings \
    FriApkBridge \
    libfrios_hw_bridge

PRODUCT_SYSTEM_DEFAULT_PROPERTIES += \
    ro.frios.version=1.0.0-Aurora \
    ro.frios.codename=Prism \
    ro.frios.api_level=1 \
    ro.boot.bootanimation.fps=120 \
    persist.sys.frios.boot_chime=0 \
    ro.config.notification_sound=FriPulse.ogg \
    ro.sf.lcd_density=440

PRODUCT_COPY_FILES += \
    vendor/frios/media/bootanimation.zip:$(TARGET_COPY_OUT_PRODUCT)/media/bootanimation.zip
