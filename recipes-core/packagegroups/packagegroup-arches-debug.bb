SUMMARY = "Arches validation and diagnostic tools"
DESCRIPTION = "Target-side tools for SDK validation, profiling, debugging, and hardware diagnostics"
LICENSE = "AGPL-3.0-only"

inherit packagegroup

RDEPENDS:${PN} = " \
    bash \
    gdb \
    gdbserver \
    perf \
    strace \
    ltrace \
    valgrind \
    lsof \
    iproute2 \
    ethtool \
    sysstat \
    ptest-runner \
"