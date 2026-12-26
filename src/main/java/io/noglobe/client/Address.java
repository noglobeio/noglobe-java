package io.noglobe.client;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

/**
 * Where a server is.
 *
 * @param origin for example {@code https://files.example.com:8443}
 * @param host as in the header {@code Host}: with the port unless it is the usual one
 */
record Address(String origin, String host) {
  static Address of(String name, String text) {
    // The text is not repeated in the message: it may have a password in it.
    var wrong = new IllegalArgumentException(name + " must be like https://files.example.com");
    URI u;
    try {
      u = new URI(text == null ? "" : text);
    } catch (URISyntaxException e) {
      throw wrong;
    }
    String scheme = u.getScheme() == null ? "" : u.getScheme().toLowerCase(Locale.ROOT);
    boolean known = scheme.equals("http") || scheme.equals("https");
    if (!known || u.getHost() == null || u.getUserInfo() != null || u.getPort() == 0 || u.getPort() > 65535) {
      throw wrong;
    }
    if (!(u.getRawPath().isEmpty() || u.getRawPath().equals("/")) || u.getRawQuery() != null || u.getRawFragment() != null) {
      throw wrong;
    }
    String host = u.getHost().toLowerCase(Locale.ROOT);
    if (u.getPort() != -1 && u.getPort() != (scheme.equals("https") ? 443 : 80)) {
      host += ":" + u.getPort();
    }
    return new Address(scheme + "://" + host, host);
  }
}
