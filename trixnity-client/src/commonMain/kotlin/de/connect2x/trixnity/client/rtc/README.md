# MatrixRTC Core (Draft)

This package contains the first upstream-ready MatrixRTC core state machine.

Current scope:
- normalized slot/member models (`MatrixRtcSlotEvent`, `MatrixRtcMemberEvent`)
- pure room-level state machine (`MatrixRtcService`)
- derived room state (`MatrixRtcRoomState`) with phases:
  - `IDLE`
  - `INCOMING`
  - `IN_CALL`

Out of scope in this draft:
- parsing raw sync JSON
- sending Matrix events
- call provider integration (Element Call / WebRTC)
- UI/view models

This split keeps protocol logic independent from app/provider code and is intended
to be used as a base for a future `RtcService` API in `trixnity-client`.
