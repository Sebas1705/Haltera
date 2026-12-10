package es.sebas1705.haltera.feature.exercises.ui.common

import coil3.ImageLoader
import coil3.PlatformContext
import coil3.network.ktor3.KtorNetworkFetcherFactory

/**
 * The one image loader of the feature: the detail screen and the list thumbnails share its memory cache and
 * Coil's default disk cache, so a frame seen in the detail screen shows up in the list without another
 * download. Frame URLs are pinned to a commit, so a cached frame never needs revalidating; a request with
 * `networkCachePolicy(CachePolicy.DISABLED)` (the list thumbnails) fails instead of downloading.
 */
internal object FrameImages {
    private var loader: ImageLoader? = null

    /** Called from composition (main thread) only. */
    fun loader(context: PlatformContext): ImageLoader = loader ?: ImageLoader.Builder(context)
        .components { add(KtorNetworkFetcherFactory()) }
        .build()
        .also { loader = it }
}
