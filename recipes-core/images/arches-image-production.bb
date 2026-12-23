SUMMARY = "Arches OS production image"
DESCRIPTION = "Arches platform base with HAL, WebConfig and Instrumentation. No validation client."
LICENSE = "AGPL-3.0-only"

# Overrides the kas local.conf flags for this image only.
ARCHES_IVV = "0"
ARCHES_INSTRUMENTATION = "1"

require recipes-core/images/arches-image.bb
