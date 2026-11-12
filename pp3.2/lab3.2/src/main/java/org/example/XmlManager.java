package org.example;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class XmlManager {
    private static final String DATE_PATTERN = "dd.MM.yyyy";

    public void writeToXml(String xmlFilePath, AbstractStorage storage) {
        try {
            DocumentBuilderFactory docFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder docBuilder = docFactory.newDocumentBuilder();

            Document doc = docBuilder.newDocument();
            Element rootElement = doc.createElement("dishwashers");
            doc.appendChild(rootElement);

            SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN);
            List<Dishwasher> items = storage.getAllAsList();

            for (Dishwasher dw : items) {
                Element dwElement = doc.createElement("dishwasher");
                dwElement.setAttribute("id", String.valueOf(dw.getId()));
                rootElement.appendChild(dwElement);

                appendChildElement(doc, dwElement, "brand", dw.getBrand());
                appendChildElement(doc, dwElement, "model", dw.getModel());
                appendChildElement(doc, dwElement, "installationType", dw.getInstallationType());
                appendChildElement(doc, dwElement, "capacitySets", String.valueOf(dw.getCapacitySets()));
                appendChildElement(doc, dwElement, "energyClass", dw.getEnergyClass());
                appendChildElement(doc, dwElement, "waterConsumption", String.format(Locale.US, "%.1f", dw.getWaterConsumption()));
                appendChildElement(doc, dwElement, "releaseDate", sdf.format(dw.getReleaseDate()));
                appendChildElement(doc, dwElement, "price", String.format(Locale.US, "%.2f", dw.getPrice()));
            }

            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://apache.org}indent-amount", "4");

            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(new File(xmlFilePath));
            transformer.transform(source, result);

            System.out.println("Данные успешно сохранены в XML файл: " + xmlFilePath);
        } catch (Exception e) {
            System.err.println("Ошибка при записи в XML: " + e.getMessage());
        }
    }

    private void appendChildElement(Document doc, Element parent, String tagName, String textValue) {
        Element elem = doc.createElement(tagName);
        elem.appendChild(doc.createTextNode(textValue));
        parent.appendChild(elem);
    }

    public boolean validateXmlWithXsd(String xmlFilePath, String xsdFilePath) {
        try {
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = factory.newSchema(new File(xsdFilePath));
            Validator validator = schema.newValidator();
            validator.validate(new StreamSource(new File(xmlFilePath)));
            System.out.println("XML файл успешно прошел проверку по XSD схеме!");
            return true;
        } catch (Exception e) {
            System.err.println("Ошибка валидации XML по XSD: " + e.getMessage());
            return false;
        }
    }

    public void readFromXml(String xmlFilePath, String xsdFilePath, AbstractStorage listStorage, AbstractStorage mapStorage) {
        File xmlFile = new File(xmlFilePath);
        if (!xmlFile.exists()) {
            System.out.println("Файл " + xmlFilePath + " не найден. Сначала сохраните данные в XML.");
            return;
        }

        if (!validateXmlWithXsd(xmlFilePath, xsdFilePath)) {
            System.out.println("Чтение XML отменено из-за несоответствия XSD схеме.");
            return;
        }

        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(xmlFile);
            doc.getDocumentElement().normalize();

            listStorage.clear();
            mapStorage.clear();

            SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN);
            NodeList nodeList = doc.getElementsByTagName("dishwasher");

            for (int i = 0; i < nodeList.getLength(); i++) {
                Node node = nodeList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element elem = (Element) node;

                    int id = Integer.parseInt(elem.getAttribute("id"));
                    String brand = getTagValue("brand", elem);
                    String model = getTagValue("model", elem);
                    String type = getTagValue("installationType", elem);
                    int capacity = Integer.parseInt(getTagValue("capacitySets", elem));
                    String energyClass = getTagValue("energyClass", elem);
                    double water = Double.parseDouble(getTagValue("waterConsumption", elem));
                    Date releaseDate = sdf.parse(getTagValue("releaseDate", elem));
                    double price = Double.parseDouble(getTagValue("price", elem));

                    Dishwasher dw = new Dishwasher(id, brand, model, type, capacity, energyClass, water, releaseDate, price);
                    listStorage.add(dw);
                    mapStorage.add(dw);
                }
            }
            System.out.println("Данные успешно загружены из XML файла: " + xmlFilePath);
        } catch (Exception e) {
            System.err.println("Ошибка при чтении XML: " + e.getMessage());
        }
    }

    private String getTagValue(String tag, Element element) {
        return element.getElementsByTagName(tag).item(0).getTextContent();
    }
}
