package com.adityasingh.agent.tools;

import com.adityasingh.agent.dto.ToolResult;
import org.jsoup.Connection;
import org.jsoup.HttpStatusException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpTimeoutException;

@Component
public class WebPageFetch {

    private static final int MAX_REDIRECTS = 3;

    @Tool(
        name = "webPageFetch",
        description = "Reads the text of a public web page from an http or https URL. Long pages are shortened."
    )
    public ToolResult fetchWebPage(String url) {
        // Implement the logic to fetch the web page content from the given URL
        if(url == null || url.isBlank()) {
            return ToolResult.error("URL cannot be null or empty.", "INVALID_URL");
        }
        URI uri;
        try {
            uri = URI.create(url);
        } catch (IllegalArgumentException e) {
            return ToolResult.error("Invalid URL format. Please provide a valid URL.", "INVALID_URL");
        }
        Connection.Response response = null;

        // The first request plus up to MAX_REDIRECTS redirects
        for(int request = 0; request <= MAX_REDIRECTS; request++) {

            // Every address is checked, including the ones we are redirected to
            ToolResult urlError = checkUrl(uri);
            if(urlError != null) {
                return urlError;
            }

            try {
                response = Jsoup.connect(uri.toString())
                        .timeout(10_000)
                        .maxBodySize(1_000_000)
                        .followRedirects(false)
                        .ignoreContentType(true)
                        .execute();
            } catch (HttpStatusException e) {
                return ToolResult.error("Page returned HTTP status " + e.getStatusCode(), "HTTP_ERROR");
            } catch (SocketTimeoutException | HttpTimeoutException e) {
                return ToolResult.error("The page took too long to respond.", "TIMEOUT");
            } catch (IOException e) {
                return ToolResult.error("Could not fetch the page: " + e.getMessage(), "FETCH_FAILED");
            }

            if(!isRedirect(response)) {
                break;
            }

            String location = response.header("Location");
            if(location == null || location.isBlank()) {
                return ToolResult.error("The page redirected without giving a new address.", "FETCH_FAILED");
            }

            try {
                // resolve() also handles relative addresses such as /login
                uri = uri.resolve(location);
            } catch (IllegalArgumentException e) {
                return ToolResult.error("The page redirected to a badly formed address.", "INVALID_URL");
            }
        }

        if(isRedirect(response)) {
            return ToolResult.error("The page redirected more than " + MAX_REDIRECTS + " times.", "TOO_MANY_REDIRECTS");
        }

        if(!isTextContent(response.contentType())) {
            return ToolResult.error("Unsupported content type: " + response.contentType(), "UNSUPPORTED_CONTENT");
        }

        Document document = null;
        try {
            document = response.parse();
        } catch (IOException e) {
            return ToolResult.error("Could not read the page: " + e.getMessage(), "FETCH_FAILED");
        }

        if(document.body() == null){
            return ToolResult.error("The page has no readable HTML content.", "UNSUPPORTED_CONTENT");
        }

        document.select("script, style, noscript, nav, footer").remove();

        String content = document.body().text();

        if(content.isBlank()){
            return ToolResult.error("The fetched web page content is empty.", "EMPTY_CONTENT");
        }

        if(content.length() > 6000){
            content = content.substring(0, 6000) + "...";
        }

        return ToolResult.ok("content: " + content);
    }

    // 3xx status codes mean "the page is at another address"
    private boolean isRedirect(Connection.Response response) {
        return response.statusCode() >= 300 && response.statusCode() < 400;
    }

    // Allows text, HTML and XML. Rejects files such as images and PDFs
    private boolean isTextContent(String contentType) {
        if(contentType == null) {
            return false;
        }
        String type = contentType.toLowerCase();
        return type.startsWith("text/") || type.contains("html") || type.contains("xml");
    }

    // Returns an error result if the URL must not be fetched, or null if it is allowed
    private ToolResult checkUrl(URI uri) {
        if(!"http".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(uri.getScheme())) {
            return ToolResult.error("Invalid URL scheme. Please provide a valid HTTP or HTTPS URL.", "INVALID_URL");
        }

        if(uri.getHost() == null || uri.getHost().isBlank()) {
            return ToolResult.error("Invalid URL host. Please provide a valid URL with a host.", "INVALID_URL");
        }

        try {
            InetAddress[] address = InetAddress.getAllByName(uri.getHost());

            if(isInternal(address)) {
                return ToolResult.error("Access to internal or private IP addresses is not allowed.", "INTERNAL_IP");
            }

        } catch (UnknownHostException e) {
            return ToolResult.error("Unknown host: " + uri.getHost(), "UNKNOWN_HOST");
        }

        return null;
    }

    private boolean isInternal(InetAddress[] address) {
        for(InetAddress addr : address){
            if(addr.isAnyLocalAddress() || addr.isLoopbackAddress() || addr.isLinkLocalAddress() || addr.isSiteLocalAddress() || addr.isMulticastAddress()){
                return true;
            }
        }
        return false;
    }
}
