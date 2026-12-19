# TH15 Android native build (ndk-build).
#
# Modules:
#   SDL2      shared  <- third_party/SDL2/Android.mk (upstream, unmodified)
#   freetype  static  <- third_party/freetype amalgamations + NDK zlib
#   main      shared  <- th15 game/ + upstream host src/ (minus Switch main) +
#                        portable/sdl/Renderer.cpp + android-host/AndroidMain.cpp
#
# The build script maps the workspace root to a temporary ASCII drive letter
# with `subst`; GNU make on Windows cannot stat the Chinese workspace path.
LOCAL_PATH := $(call my-dir)
JNI_PATH := $(LOCAL_PATH)

# th15-port/android/app/src/main/jni -> workspace root
TH15_ROOT := $(abspath $(JNI_PATH)/../../../../../..)
TH15_PORT := $(TH15_ROOT)/th15-port
TH15_TP   := $(TH15_ROOT)/third_party
TH15_APP  := $(TH15_PORT)/android/app/src/main

ifeq ($(wildcard $(TH15_PORT)/game/Types.hpp),)
$(error TH15_ROOT resolved to '$(TH15_ROOT)' but th15-port/game/Types.hpp is missing; run the Gradle build through scripts/build-apk.ps1 or use an ASCII subst drive)
endif
ifeq ($(wildcard $(TH15_TP)/SDL2/Android.mk),)
$(error SDL2 sources missing under '$(TH15_TP)'; restore third_party/SDL2)
endif
ifeq ($(wildcard $(TH15_TP)/freetype/include/freetype/freetype.h),)
$(error FreeType sources missing under '$(TH15_TP)'; restore third_party/freetype)
endif

# ---------------------------------------------------------------------- SDL2
SDL2_PATH := $(TH15_TP)/SDL2
include $(CLEAR_VARS)
LOCAL_PATH := $(SDL2_PATH)
include $(SDL2_PATH)/Android.mk
LOCAL_PATH := $(JNI_PATH)

# ------------------------------------------------------------------ FreeType
FREETYPE_PATH := $(TH15_TP)/freetype
include $(CLEAR_VARS)
LOCAL_PATH := $(FREETYPE_PATH)
LOCAL_MODULE := freetype
LOCAL_SRC_FILES := \
  src/base/ftbase.c src/base/ftsystem.c src/base/ftinit.c src/base/ftdebug.c \
  src/base/ftbbox.c src/base/ftbdf.c src/base/ftbitmap.c src/base/ftcid.c \
  src/base/ftfstype.c src/base/ftgasp.c src/base/ftglyph.c src/base/ftgxval.c \
  src/base/ftmm.c src/base/ftotval.c src/base/ftpatent.c src/base/ftpfr.c \
  src/base/ftstroke.c src/base/ftsynth.c src/base/fttype1.c src/base/ftwinfnt.c \
  src/autofit/autofit.c \
  src/bdf/bdf.c \
  src/cff/cff.c \
  src/cid/type1cid.c \
  src/gzip/ftgzip.c \
  src/hvf/hvf.c \
  src/lzw/ftlzw.c \
  src/pcf/pcf.c \
  src/pfr/pfr.c \
  src/psaux/psaux.c \
  src/pshinter/pshinter.c \
  src/psnames/psnames.c \
  src/raster/raster.c \
  src/sdf/sdf.c \
  src/sfnt/sfnt.c \
  src/smooth/smooth.c \
  src/svg/svg.c \
  src/truetype/truetype.c \
  src/type1/type1.c \
  src/type42/type42.c \
  src/winfonts/winfnt.c
LOCAL_C_INCLUDES := $(FREETYPE_PATH)/include
LOCAL_EXPORT_C_INCLUDES := $(FREETYPE_PATH)/include
LOCAL_CFLAGS := -O2 -fno-strict-aliasing -DFT2_BUILD_LIBRARY \
  -Wno-unused-function -Wno-unused-variable -Wno-unused-but-set-variable
LOCAL_LDLIBS := -lz
include $(BUILD_STATIC_LIBRARY)

# ------------------------------------------------------------------ TH15
include $(CLEAR_VARS)
LOCAL_PATH := $(TH15_PORT)

HOST_SRC := $(patsubst $(TH15_PORT)/%,%,$(wildcard $(TH15_PORT)/src/*.cpp))
HOST_SRC := $(filter-out src/main.cpp,$(HOST_SRC))
GAME_SRC := $(patsubst $(TH15_PORT)/%,%,$(wildcard $(TH15_PORT)/game/*.cpp))

LOCAL_MODULE := main
LOCAL_SRC_FILES := $(GAME_SRC) $(HOST_SRC) \
  portable/sdl/Renderer.cpp \
  android-host/AndroidMain.cpp

LOCAL_C_INCLUDES := \
  $(TH15_PORT)/src \
  $(TH15_PORT)/android-host/generated \
  $(TH15_PORT)/portable/sdl \
  $(TH15_PORT)/game

# Preserve the upstream code-generation contract: no FMA contraction, no
# strict aliasing, no exceptions/RTTI. It is important for deterministic
# replay/RNG behaviour on AArch64.
LOCAL_CFLAGS := -O2 -ffp-contract=off -fno-strict-aliasing \
  -DTH_NATIVE_PLATFORM=1 -DTH15_DEVELOPMENT_HARNESS=0
LOCAL_CPPFLAGS := -std=c++17 -fno-exceptions -fno-rtti \
  -Wno-misleading-indentation -Wno-parentheses \
  -Wno-unused-variable -Wno-unused-but-set-variable -Wno-sign-compare \
  -Wno-unused-function

LOCAL_SHARED_LIBRARIES := SDL2
LOCAL_STATIC_LIBRARIES := freetype
# GLES 3.0 entry points live in libGLESv3.so on Android (same system lib as
# libGLESv2.so, but the v3 stub exposes the ES3 symbols).
LOCAL_LDLIBS := -lGLESv3 -lEGL -landroid -llog -lz -lm -ldl

include $(BUILD_SHARED_LIBRARY)
