# Lens and spatial boundary

> K02 update · [Optional ARCore implementation, uncertainty and field limits](../../reports/K02/ar-validation.md). The material below records the earlier assessment.

K01 uses CameraX with an activity lifecycle, explicit permission request, off/denied/unavailable states, optional camera hardware and a stop control. Leaving Lens unbinds preview and invalidates late callbacks. No recording, inference, frame transport or overlaid detection. Device preview uses the real CameraX pipeline even when the sensor feed comes from an emulator.

A 3D viewer renders geometry. A camera preview displays pixels. Recognition predicts identity. AR requires a tracked relationship with the world. Spatial verification additionally requires a validated procedure, measurements, tracking quality and evidence. None of the last three is implemented.

For K02 use [AR Optional](https://developers.google.com/ar/develop/java/enable-arcore) and the [device list](https://developers.google.com/ar/devices). Check service installation and availability before creating a session. Release CameraX before opening ARCore, resume the session with the activity and pause/close on exit. Treat tracking loss as invalidating every active check. Relocalise a known physical marker, verify its size and pose, then recreate anchors. Spatial.java and the Procedure contract reserve IDs, model version, confidence, pose and revision. Hide unsupported actions and keep text steps available.

Start with the unpowered Uno R3, labelled breadboard, normally open switch and D2/GND route. Use consented images of exact boards and independent ground truth for contact positions. Validate pose reprojection, occlusion and pin visibility before suggesting an annotation. A mentor and independent functional tally are still required. Camera evidence cannot establish continuity or safety.
