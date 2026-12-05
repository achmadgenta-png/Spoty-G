package com.metrolist.innertube

import okhttp3.Dns
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.dnsoverhttps.DnsOverHttps
import java.net.InetAddress
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

/**
 * DNS that survives a broken / blocking Private DNS (DNS-over-TLS) setting.
 *
 * Android's system Private DNS is used first, so normal setups behave exactly
 * as before. If the system resolver fails (UnknownHostException — e.g. the
 * Private DNS provider blocks youtubei.googleapis.com / googlevideo.com, or
 * is unreachable), we retry the same hostname over DNS-over-HTTPS, first
 * Cloudflare then Google. The DoH clients use a bootstrap OkHttpClient with
 * the plain system resolver and literal bootstrap IPs, so they never recurse
 * into this resolver.
 *
 * This only fixes DNS-level blocking. If the operator / Private DNS provider
 * also blocks the resolved YouTube IPs themselves, DoH cannot help and the
 * user still has to turn Private DNS off.
 *
 * Set [enabled] = false from Settings to restore pure system-DNS behaviour.
 */
object FallbackDns : Dns {

    @Volatile
    var enabled: Boolean = true

    private val bootstrapClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    private val dohResolvers: List<Dns> by lazy {
        listOf(
            DnsOverHttps.Builder()
                .client(bootstrapClient)
                .url("https://cloudflare-dns.com/dns-query".toHttpUrl())
                .bootstrapDnsHosts(
                    listOf(
                        InetAddress.getByName("1.1.1.1"),
                        InetAddress.getByName("1.0.0.1"),
                    ),
                )
                .includeIPv6(false)
                .build(),
            DnsOverHttps.Builder()
                .client(bootstrapClient)
                .url("https://dns.google/dns-query".toHttpUrl())
                .bootstrapDnsHosts(
                    listOf(
                        InetAddress.getByName("8.8.8.8"),
                        InetAddress.getByName("8.8.4.4"),
                    ),
                )
                .includeIPv6(false)
                .build(),
        )
    }

    override fun lookup(hostname: String): List<InetAddress> {
        if (!enabled) return Dns.SYSTEM.lookup(hostname)
        try {
            return Dns.SYSTEM.lookup(hostname)
        } catch (e: UnknownHostException) {
            // Fall through to DoH below.
        }
        var lastError: Exception? = null
        for (resolver in dohResolvers) {
            try {
                return resolver.lookup(hostname)
            } catch (e: Exception) {
                lastError = e
            }
        }
        throw UnknownHostException(
            "FallbackDns: system DNS and DNS-over-HTTPS both failed for $hostname" +
                (lastError?.let { ": ${it.message}" } ?: ""),
        )
    }

    /** An OkHttpClient that resolves through this fallback DNS. */
    fun newOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder().dns(this).build()

    /** Apply this resolver to an existing builder (keeps its other settings). */
    fun applyTo(builder: OkHttpClient.Builder): OkHttpClient.Builder =
        builder.dns(this)
}
