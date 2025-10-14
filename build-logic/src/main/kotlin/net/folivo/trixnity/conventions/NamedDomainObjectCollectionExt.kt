package net.folivo.trixnity.conventions

import org.gradle.api.NamedDomainObjectCollection
import org.gradle.api.NamedDomainObjectProvider

internal inline val <T : Any> NamedDomainObjectCollection<T>.providers: Iterator<NamedDomainObjectProvider<T>>
    get() = NamedDomainObjectProviderIterator(this)

internal fun <T : Any> NamedDomainObjectCollection<T>.current(action: (NamedDomainObjectProvider<T>) -> Unit) =
    providers.forEach(action)

internal class NamedDomainObjectProviderIterator<T : Any>(private val collection: NamedDomainObjectCollection<T>) :
    Iterator<NamedDomainObjectProvider<T>> {
    private val inner = collection.names.iterator()

    override fun hasNext(): Boolean = inner.hasNext()
    override fun next(): NamedDomainObjectProvider<T> = collection.named(inner.next())
}