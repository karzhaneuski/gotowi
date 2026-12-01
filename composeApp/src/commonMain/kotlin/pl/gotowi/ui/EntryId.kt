package pl.gotowi.ui

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal fun entryId() = Uuid.random().toString()
