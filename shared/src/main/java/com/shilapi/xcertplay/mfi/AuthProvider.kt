package com.shilapi.xcertplay.mfi

/**
 * Source of iAP2 accessory authentication for the wired session.
 *
 * The protocol layer ([Iap2MfiAuthenticationClient] driving an [MfiAuthenticator]) is the
 * public upstream DiPlay design (shihabal3amri/DiPlay, GPL-3.0; this repository carries the
 * same licence). What open source cannot supply is the credential itself: a real MFi
 * certificate and its signing key only come from Apple-licensed MFi hardware (an
 * authentication coprocessor) or an accessory identity the owner is entitled to use.
 * Nothing here fabricates, extracts or bypasses that credential.
 */
interface AuthProvider {
    /** True only when [authenticator] can actually answer a challenge. */
    val available: Boolean

    /** The authenticator to hand to [Iap2MfiAuthenticationClient], or null when unavailable. */
    fun authenticator(): MfiAuthenticator?
}

/** Adapts an existing [MfiAuthenticator] (local coprocessor, remote service, ...) as a provider. */
class MfiAuthProvider(private val delegate: MfiAuthenticator) : AuthProvider {
    override val available: Boolean = true
    override fun authenticator(): MfiAuthenticator = delegate
}

/**
 * Placeholder for builds with no lawful MFi credential attached. Authentication is reported
 * as unavailable instead of being faked; the wired flow then surfaces its existing
 * "cannot load CarPlay authentication" path rather than starting a session it cannot prove.
 */
object NoOpAuthProvider : AuthProvider {
    override val available: Boolean = false
    override fun authenticator(): MfiAuthenticator? = null
}
