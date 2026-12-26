package io.noglobe.client;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.stream.IntStream;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

/** The few things that an answer of the S3 API is asked for. */
record Xml(Element element) {
  /** This is not XML. */
  static final class Malformed extends IOException {
    private static final long serialVersionUID = 1L;

    Malformed(Throwable cause) {
      super("the answer of the server is not XML", cause);
    }
  }

  static Xml parse(byte[] text) throws IOException {
    try {
      // The parser of the JDK, whatever else is on the class path. Without DTDs there are no entities.
      var factory = DocumentBuilderFactory.newDefaultInstance();
      factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
      var parser = factory.newDocumentBuilder();
      parser.setErrorHandler(new DefaultHandler()); // the usual one prints
      return new Xml(parser.parse(new ByteArrayInputStream(text)).getDocumentElement());
    } catch (SAXException e) {
      throw new Malformed(e);
    } catch (ParserConfigurationException e) {
      throw new IllegalStateException(e);
    }
  }

  /** The text of the first element with this name. */
  String text(String name, String otherwise) {
    var found = element.getElementsByTagName(name).item(0);
    return found == null ? otherwise : found.getTextContent();
  }

  List<Xml> all(String name) {
    var found = element.getElementsByTagName(name);
    return IntStream.range(0, found.getLength()).mapToObj(i -> new Xml((Element) found.item(i))).toList();
  }
}
