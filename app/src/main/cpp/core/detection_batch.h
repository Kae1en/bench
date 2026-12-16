#ifndef BENCH_CORE_DETECTION_BATCH_H
#define BENCH_CORE_DETECTION_BATCH_H

#include <cstdint>

#include "tracker.h"

namespace bench {

/**
 * Everything the detector learned from one frame, in screen pixels.
 *
 * It is a plain fixed-size value so it can be copied between threads without allocating.
 */
struct DetectionBatch {
    Detection detections[kMaxDetections];
    int count = 0;
    /// The strongest class score anywhere in the model's output, under the confidence limit or not.
    float topScore = 0.0f;
    ScanRegion scanned;          ///< The part of the screen the detector examined.
    int64_t captureNs = 0;       ///< When the frame was on screen (steady clock).
    float inferenceMs = 0.0f;    ///< Time spent in preprocessing, the network and decoding.
};

}  // namespace bench

#endif  // BENCH_CORE_DETECTION_BATCH_H
