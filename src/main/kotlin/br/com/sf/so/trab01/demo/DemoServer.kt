package br.com.sf.so.trab01.demo

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.io.File
import java.net.InetAddress
import java.net.InetSocketAddress

private const val DEFAULT_PORT = 8765
private val FIGURES = File("docs/images")

/** Serves the demo page, by default only to this computer. Requests are handled one at a time, so timings do not overlap. */
fun startDemoServer(port: Int, host: InetAddress = InetAddress.getLoopbackAddress()): HttpServer {
    val server = HttpServer.create(InetSocketAddress(host, port), 0)

    // The figures are the same files the docs use
    server.createContext("/images/") { exchange ->
        val file = File(FIGURES, exchange.requestURI.path.substringAfterLast('/'))
        if (file.extension == "svg" && file.isFile) {
            exchange.reply(200, "image/svg+xml", file.readText())
        } else {
            exchange.reply(404, "text/plain", "not found")
        }
    }
    server.createContext("/") { exchange ->
        if (exchange.requestURI.path != "/") {
            exchange.reply(404, "text/plain", "not found")
        } else {
            val page = object {}.javaClass.getResource("/demo/index.html")!!.readText()
            exchange.reply(200, "text/html", page)
        }
    }
    server.createContext("/api/trace") { exchange ->
        val query = exchange.query()
        val trace = trace(
            perFile = query["perFile"]?.toIntOrNull()?.coerceIn(1, 6) ?: 3,
            threads = query["threads"]?.toIntOrNull()?.coerceIn(1, 8) ?: 4,
            useLock = query["lock"] != "false"
        )
        exchange.reply(200, "application/json", trace.toJson())
    }
    server.createContext("/api/strategies") { exchange ->
        exchange.reply(200, "application/json", strategyBenchmark().toJson())
    }
    server.createContext("/api/benchmark") { exchange ->
        val size = exchange.query()["size"]?.toIntOrNull()?.takeIf { it in BENCHMARK_SIZES } ?: 100_000
        exchange.reply(200, "application/json", benchmark(size).toJson())
    }

    server.start()
    return server
}

// Only numbers and booleans, so no escaping is needed
internal fun Trace.toJson(): String {
    val reads = read.joinToString(",") { """{"thread":${it.thread},"value":${it.value}}""" }
    val sorts = sort.joinToString(",") {
        """{"thread":${it.thread},"merged":${it.merged},"offset":${it.offset},"values":${it.values}}"""
    }
    return """{"expected":$expected,"read":[$reads],"list":$list,"sort":[$sorts]}"""
}

private fun HttpExchange.query(): Map<String, String> =
    requestURI.query.orEmpty().split("&").filter { "=" in it }.associate {
        it.substringBefore("=") to it.substringAfter("=")
    }

private fun HttpExchange.reply(status: Int, type: String, body: String) {
    val bytes = body.toByteArray()
    responseHeaders.add("Content-Type", "$type; charset=utf-8")
    sendResponseHeaders(status, bytes.size.toLong())
    responseBody.use { it.write(bytes) }
}

fun main(args: Array<String>) {
    val port = args.firstOrNull()?.toInt() ?: DEFAULT_PORT
    // DEMO_HOST is set by the container image, where the loopback address is not reachable from outside
    val host = System.getenv("DEMO_HOST")?.let(InetAddress::getByName) ?: InetAddress.getLoopbackAddress()
    val server = startDemoServer(port, host)
    println("Demo on http://localhost:${server.address.port} (Ctrl+C to stop)")
}
