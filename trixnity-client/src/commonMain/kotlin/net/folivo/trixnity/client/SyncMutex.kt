package net.folivo.trixnity.client

import kotlinx.coroutines.sync.Mutex

class SyncMutex : Mutex by Mutex()