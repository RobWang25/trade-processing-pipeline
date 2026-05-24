package com.uchicago.termsheet.translators;

import com.uchicago.termsheet.canonical.CanonicalTrade;
import com.uchicago.termsheet.canonical.CanonicalTradeBuilder;
import com.uchicago.termsheet.canonical.CashflowLeg;
import com.uchicago.termsheet.canonical.MultiLegProduct;
import com.uchicago.termsheet.canonical.OptionLeg;
import com.uchicago.termsheet.canonical.Product;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Concrete translator for the XML input format. Adapter over the JDK's DOM API.
 */
public final class XmlTradeTranslator extends AbstractTradeTranslator<Document> {

    @Override
    protected Document parse(String body) throws TranslationException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setNamespaceAware(false);
            javax.xml.parsers.DocumentBuilder builder = factory.newDocumentBuilder();
            return builder.parse(new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new TranslationException("invalid XML: " + e.getMessage(), e);
        }
    }

    @Override
    protected CanonicalTrade toCanonical(Document doc) throws TranslationException {
        try {
            Element root = doc.getDocumentElement();
            return new CanonicalTradeBuilder()
                    .withTradeId(text(root, "tradeId"))
                    .withBook(text(root, "book"))
                    .withCounterparty(text(root, "counterparty"))
                    .withTradeDate(LocalDate.parse(text(root, "tradeDate")))
                    .withProduct(buildProduct(firstChildElement(root, "product")))
                    .build();
        } catch (Exception e) {
            throw new TranslationException("failed to map XML: " + e.getMessage(), e);
        }
    }

    private Product buildProduct(Element node) throws TranslationException {
        String type = node.getAttribute("type");
        switch (type) {
            case "cashflow":
                return new CashflowLeg(
                        text(node, "legId"),
                        Double.parseDouble(text(node, "notional")),
                        text(node, "currency"),
                        Double.parseDouble(text(node, "rate")),
                        Integer.parseInt(text(node, "paymentMonths")));
            case "option":
                return new OptionLeg(
                        text(node, "legId"),
                        Double.parseDouble(text(node, "notional")),
                        text(node, "currency"),
                        OptionLeg.Kind.valueOf(text(node, "kind").toUpperCase()),
                        text(node, "underlying"),
                        Double.parseDouble(text(node, "strike")),
                        Double.parseDouble(text(node, "spot")),
                        Double.parseDouble(text(node, "volatility")),
                        Double.parseDouble(text(node, "timeToExpiryYears")));
            case "composite": {
                List<Product> children = new ArrayList<>();
                Element childrenEl = firstChildElement(node, "children");
                NodeList kids = childrenEl.getChildNodes();
                for (int i = 0; i < kids.getLength(); i++) {
                    Node n = kids.item(i);
                    if (n instanceof Element) {
                        children.add(buildProduct((Element) n));
                    }
                }
                return new MultiLegProduct(text(node, "legId"), text(node, "currency"), children);
            }
            default:
                throw new TranslationException("unknown product type: " + type);
        }
    }

    private static String text(Element parent, String tag) {
        NodeList nl = parent.getElementsByTagName(tag);
        if (nl.getLength() == 0) return "";
        return nl.item(0).getTextContent().trim();
    }

    private static Element firstChildElement(Element parent, String tag) {
        return (Element) parent.getElementsByTagName(tag).item(0);
    }
}
