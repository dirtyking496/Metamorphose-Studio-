# Face AI engine architecture

## Product constraints
- Android API 26+, Kotlin/Compose.
- Local-first processing; no photo/video upload by default.
- Camera and imported-video paths must share the same frame-processing contract.
- Face transformations are enabled only for media the user owns or has permission to edit. No impersonation or deceptive presentation.
- Never bundle model weights until their exact source, version, checksum, redistribution rights and commercial-use terms have been reviewed.

## Current verified foundation
- MediaPipe Face Landmarker task: 478 3D landmarks, 52 blendshape scores and facial transformation matrices. The Android app currently downloads the task bundle and verifies its SHA-256 during preBuild.
- ML Kit currently supplies the live camera's facial contours.
- CameraX preview and Media3 imported-video preview exist.
- These components detect and track faces; they do not perform generative face replacement.

## Runtime architecture
1. Frame source
   - CameraX ImageAnalysis for live camera.
   - Media3 frame extraction/Transformer-compatible pipeline for imported video.
   - Normalize orientation, mirroring, timestamps and color format.
2. Face tracking
   - One long-lived MediaPipe FaceLandmarker in VIDEO mode.
   - Monotonic timestamps; bounded single-frame queue (latest-frame strategy for live camera).
   - Return landmarks, blendshapes and facial transform matrix in a normalized coordinate space.
3. Model runtime
   - ONNX Runtime Android for approved ONNX models.
   - LiteRT for approved TFLite/LiteRT models and CPU/GPU/NPU delegates.
   - Model manifest records id, version, format, input/output tensors, SHA-256, source URL, license, attribution, minimum RAM and accelerator support.
   - Model loading is optional and fails closed: no model means no claim of AI replacement.
4. Renderer
   - GPU-first OpenGL ES renderer; CPU fallback for still images.
   - Align face ROI using landmarks; run segmentation/mask inference; warp result to target geometry; feather mask; color-match; temporal smoothing to reduce flicker.
   - Render camera preview as a texture and composite the processed face in the same frame.
   - Preserve audio/video timestamps for video export.
5. Export
   - Decode -> process frame -> encode via MediaCodec/Media3 Transformer.
   - Keep original audio track when possible; report unsupported codecs/resolution instead of claiming 4K universally.
   - Export to user-selected destination; no silent upload.

## Model selection and licensing gate
- Face Landmarker is suitable for geometry and expression tracking, not identity replacement.
- Face parsing/segmentation models can support masks, makeup and localized stylization but do not replace identity.
- Common FaceFusion/InsightFace swapper weights such as inswapper_128 and ArcFace variants are marked non-commercial or carry restrictive upstream terms in the reviewed model listings. Do not package them in a distributable app without a separate written license.
- A commercial face-swap SDK may be evaluated only after obtaining its Android SDK, price schedule, privacy terms, offline/runtime requirements, redistribution rights and proof of a working Android integration.
- Prefer a permissively licensed segmentation/stylization model for the first genuine on-device effect; keep identity swap behind a separately licensed model adapter.

## Delivery stages
- Stage A: connect MediaPipe output to the camera renderer and validate alignment/mirroring/rotation on devices.
- Stage B: integrate a licensed segmentation/stylization model and render one real pixel-level effect.
- Stage C: reuse the same frame processor for imported videos and encode MP4 with audio preservation.
- Stage D: evaluate a separately licensed identity-swap model; only then enable face replacement.
- Stage E: profile thermal load, memory, latency and quality on target Samsung devices; advertise 4K only where the device pipeline supports it.

## Acceptance criteria
- No model is reported ready unless its file checksum and tensor contract pass validation.
- Live effect must remain aligned during head rotation, expressions and camera movement.
- No unbounded frame queue; live preview prioritizes freshness.
- Video export must preserve duration and audio sync, and clearly report output resolution.
- Consent notice and synthetic-media disclosure are visible before export.
