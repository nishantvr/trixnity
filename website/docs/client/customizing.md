---
sidebar_position: 15
---

# Customizing

The client can be customized via dependency injection:

```kotlin
matrixClient.login(...){
    modulesFactories += ::createCustomModule
}
```

Be aware to always create new modules because a module saves your class instances and therefore is reused, which we
don't want!

## Custom events

### Register event in EventContentSerializerMappings

One goal in developing Trixnity was the ability to add custom events. This is achieved by mapping event types to serializers. In this example, 
we added a new message event: `net.folivo.dino`. As a developer, you can then receive events of this Kotlin type like all other default events.

```kotlin
@Serializable
data class DinoEventContent(
    val dinoCount: Long,
) : MessageEventContent {
    // just ignore these properties when you don't need them
    override val relatesTo: RelatesTo? = null
    override val mentions: Mentions? = null
    override val externalUrl: String? = null
}

// add the module to MatrixClient as shown above
val customMappingsModule = module {
    single<EventContentSerializerMappings> {
        DefaultEventContentSerializerMappings +
                createEventContentSerializerMappings {
                    messageOf<DinoEventContent>("net.folivo.dino")
                    // or if you have a custom serializer
                    // messageOf("net.folivo.dino", DingoEventContentSerializer)
                }
    }
}
```

### Register event in OutboxMessageMediaUploaderMappings

If are using the outbox with your custom event and it does contain media uris (mxc), you should extend
`OutboxMessageMediaUploaderMappings`. It is needed to replace all internal cache uris with the actual media uri (mxc)
after upload and before sending the event to the server.

```kotlin
// add the module to MatrixClient as shown above
val customMappingsModule = module {
    single<OutboxMessageMediaUploaderMappings> {
        DefaultOutboxMessageMediaUploaderMappings +
                createOutboxMessageMediaUploaderMappings {
                    of(dinoEventContentMediaUploader)
                }
    }
}
```

### Register event in MediaTrackerMappings

If your custom event contain media uris (mxc), you should extend `MediaTrackerMappings`. It is needed to track all media
and delete them, when they are not needed anymore (e. g. redacted).

```kotlin
// add the module to MatrixClient as shown above
val customMappingsModule = module {
    single<MediaTrackerMappings> {
        DefaultMediaTrackerMappings +
                createMediaTrackerMappings {
                    of(dinoEventContentMediaTracker)
                }
    }
}
```