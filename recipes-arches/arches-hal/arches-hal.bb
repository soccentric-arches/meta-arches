SUMMARY = "Arches HAL — hardware abstraction layer and canonical gRPC contracts"
DESCRIPTION = "The C++ hardware abstraction layer for the Jetson target, plus the \
generated protobuf/gRPC contract libraries (hal, hal.common, hal.modules.*) that \
Arches-Client and Arches-Server consume. Also carries the STM32 co-processor link."
HOMEPAGE = "https://github.com/soccentric-arches/Arches-HAL"
LICENSE = "AGPL-3.0-only"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/AGPL-3.0-only;md5=73f1eb20517c55bf9493b7dd6e480788"

SRC_URI = "git://github.com/soccentric-arches/Arches-HAL.git;protocol=https;branch=master"
# Pinned rather than AUTOREV, for the same reason instrumentation.bb is: an
# image with an OTA story must be reproducible from a tag (Task.md D-13).
SRCREV = "8616655f5e4e18a32a005d98d9d62838bfa3b398"
PV = "1.0+git${SRCPV}"
S = "${WORKDIR}/git"

inherit cmake pkgconfig

# HAL generates its own protobuf/gRPC sources at build time, so it needs the
# compilers and plugins on the host as well as the runtimes on the target.
DEPENDS = "grpc grpc-native protobuf protobuf-native abseil-cpp"

# The HAL compiles with -Werror and ignores write()/read() results in places;
# gRPC exposes Abseil only transitively, so let the linker follow DT_NEEDED.
CXXFLAGS:append = " -Wno-error=unused-result"
LDFLAGS:append = " -Wl,--copy-dt-needed-entries"

EXTRA_OECMAKE = " \
    -DCMAKE_BUILD_TYPE=Release \
    -DBUILD_TESTING=OFF \
    -DGRPC_CPP_PLUGIN=${STAGING_BINDIR_NATIVE}/grpc_cpp_plugin \
"

# The upstream CMakeLists already installs the aggregate libraries and the
# public headers, so cmake_do_install covers those. The module registry is
# data the dispatch layer reads at runtime and is not part of those rules.
do_install:append() {
    # Arches-Client links this shared proto library at runtime; the upstream
    # install rules do not ship it, so install it from the build tree.
    install -d ${D}${libdir}
    install -m 0755 ${B}/lib/libhal_protos_shared.so ${D}${libdir}/
    install -d ${D}${datadir}/arches-hal
    install -m 0644 ${S}/protos/registry/modules.yaml ${D}${datadir}/arches-hal/
}

FILES:${PN} += "${datadir}/arches-hal"

# Headers and the static archive are for building Arches-Client against, not
# for the device.
FILES:${PN}-dev = "${includedir} ${libdir}/cmake ${libdir}/pkgconfig ${datadir}/cmake"

# Upstream ships unversioned shared libraries that the client loads at runtime:
# keep them in the main package rather than -dev (where dev-elf QA rejects a
# non-symlink .so), and accept dev-so on the main package.
FILES:${PN} += "${libdir}/*.so"
INSANE_SKIP:${PN} += "dev-so"
