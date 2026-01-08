package io.ktorscope.inspect.utils

import io.ktorscope.model.HttpLogEntry

fun HttpLogEntry.generateCurlCommand(): String {
    val builder = StringBuilder()
    builder.append("curl")
    
    // Add method if not GET
    if (method.uppercase() != "GET") {
        builder.append(" -X $method")
    }
    
    // Add headers (exclude some headers that curl handles automatically)
    requestHeaders.forEach { (key, value) ->
        // Skip Content-Length as curl calculates it automatically
        if (key.lowercase() != "content-length") {
            builder.append(" \\\n  -H \"$key: $value\"")
        }
    }
    
    // Add request body if present
    requestBody?.takeIf { it.isNotBlank() }?.let { body ->
        builder.append(" \\\n  -d '${body.replace("'", "'\"'\"'")}'")
    }
    
    // Add URL
    builder.append(" \\\n  \"$url\"")
    
    return builder.toString()
}
