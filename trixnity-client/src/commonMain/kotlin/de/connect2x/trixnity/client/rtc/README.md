# MatrixRTC Core

Pure MatrixRTC room-state core for `trixnity-client`.

Included in this package:
- normalized slot/member models (`MatrixRtcSlotEvent`, `MatrixRtcMemberEvent`)
- room-level state machine (`MatrixRtcService`)
- derived room state (`MatrixRtcRoomState`) with phases:
  - `IDLE`
  - `INCOMING`
  - `IN_CALL`

Out of scope:
- parsing raw sync JSON into normalized models
- sending Matrix events
- call provider integration
- UI/view models

This split keeps protocol logic independent from provider and messenger layers
and can be reused as a base for a higher-level `RtcService` API.
