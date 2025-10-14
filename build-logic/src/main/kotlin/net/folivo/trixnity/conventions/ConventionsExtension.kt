package net.folivo.trixnity.conventions

import org.gradle.api.Named
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Optional
import org.gradle.kotlin.dsl.property
import org.gradle.plugins.signing.signatory.SignatorySupport
import org.gradle.plugins.signing.signatory.internal.pgp.InMemoryPgpSignatoryProvider
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

interface WithConventions<T> {
    fun applyConventions(others: T)
}

open class ConventionsExtension @Inject internal constructor(objects: ObjectFactory) :
    WithConventions<ConventionsExtension> {
    val group: Property<String> = objects.property()
    val version: Property<String> = objects.property()

    val jvmToolchain: Property<Int> = objects.property()

    val android: AndroidConfig = objects.newInstance(AndroidConfig::class.java)
    val signing: SigningConfig = objects.newInstance(SigningConfig::class.java)
    val publishing: PublishingConfig = objects.newInstance(PublishingConfig::class.java)

    fun android(configure: AndroidConfig.() -> Unit) = android.configure()
    fun signing(configure: SigningConfig.() -> Unit) = signing.configure()
    fun publishing(configure: PublishingConfig.() -> Unit) = publishing.configure()

    override fun applyConventions(others: ConventionsExtension) {
        group.convention(others.group)
        version.convention(others.version)

        jvmToolchain.convention(others.jvmToolchain)

        android.applyConventions(others.android)
        signing.applyConventions(others.signing)
        publishing.applyConventions(others.publishing)
    }
}

open class AndroidConfig @Inject internal constructor(objects: ObjectFactory) : WithConventions<AndroidConfig> {
    val compileSdk: Property<Int> = objects.property()
    val minSdk: Property<Int> = objects.property()

    override fun applyConventions(others: AndroidConfig) {
        compileSdk.convention(others.compileSdk)
        minSdk.convention(others.minSdk)
    }
}

open class SigningConfig @Inject internal constructor(objects: ObjectFactory) : WithConventions<SigningConfig>,
                                                                                SignatorySupport() {

    @Input
    @Optional
    val keyId: Property<String> = objects.property()

    @Input
    @Optional
    val secretKey: Property<String> = objects.property()

    @Input
    @Optional
    val password: Property<String> = objects.property()

    override fun applyConventions(others: SigningConfig) {
        keyId.convention(others.keyId)
        secretKey.convention(others.secretKey)
        password.convention(others.password)
    }

    override fun getKeyId(): String? = keyId.orNull
    override fun getName(): String? = "default"
    override fun sign(toSign: InputStream?, destination: OutputStream?) {
        InMemoryPgpSignatoryProvider(keyId.get(), secretKey.get(), password.get()).getDefaultSignatory(null)
            .sign(toSign, destination)
    }
}

open class PublishingConfig @Inject internal constructor(objects: ObjectFactory) : WithConventions<PublishingConfig> {
    val description: Property<String> = objects.property()
    val url: Property<String> = objects.property()
    val scm: Property<String> = objects.property()
    val inceptionYear: Property<String> = objects.property()

    val licenses: NamedDomainObjectContainer<LicenseConfig> = objects.domainObjectContainer(LicenseConfig::class.java)
    val developers: NamedDomainObjectContainer<DeveloperConfig> =
        objects.domainObjectContainer(DeveloperConfig::class.java)

    override fun applyConventions(others: PublishingConfig) {
        description.convention(others.description)
        url.convention(others.url)
        scm.convention(others.scm)
        inceptionYear.convention(others.inceptionYear)

        for (license in others.licenses.names) {
            licenses.register(license) {
                url.set(others.licenses.getByName(name).url)
            }
        }

        for (developer in others.developers.names) {
            developers.register(developer) {
                id.set(others.developers.getByName(name).id)
            }
        }
    }

    abstract class LicenseConfig : Named {
        abstract val url: Property<String>
    }

    abstract class DeveloperConfig : Named {
        abstract val id: Property<String>
    }
}


internal val Provider<PublishingConfig.LicenseConfig>.url: Provider<String>
    get() = flatMap(PublishingConfig.LicenseConfig::url)

internal val Provider<PublishingConfig.DeveloperConfig>.id: Provider<String>
    get() = flatMap(PublishingConfig.DeveloperConfig::id)