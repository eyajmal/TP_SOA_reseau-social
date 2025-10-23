package com.example.reseausocial;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathFactory;
import java.io.InputStream;
import java.io.File;

public class Main {

    public static boolean validateXMLSchema(File xsdFile, File xmlFile) {
        try {
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            Schema schema = factory.newSchema(xsdFile);
            Validator validator = schema.newValidator();
            validator.validate(new StreamSource(xmlFile));
            return true;
        } catch (Exception e) {
            System.out.println("Erreur validation: " + e.getMessage());
            return false;
        }
    }

    // helper pour charger Document depuis un fichier
    public static Document loadDocument(File xmlFile) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        DocumentBuilder builder = dbf.newDocumentBuilder();
        return builder.parse(xmlFile);
    }

    public static void runXPathQueries(Document doc) {
        try {
            XPathFactory xpf = XPathFactory.newInstance();
            XPath xpath = xpf.newXPath();

            System.out.println("\n--- Requête 1 : Tous les noms d'utilisateurs ---");
            XPathExpression exprNames = xpath.compile("//utilisateur/nom/text()");
            NodeList names = (NodeList) exprNames.evaluate(doc, XPathConstants.NODESET);
            for (int i = 0; i < names.getLength(); i++) System.out.println("- " + names.item(i).getNodeValue());

            System.out.println("\n--- Requête 2 : Publications contenant 'Bonjour' ---");
            XPathExpression exprBonjour = xpath.compile("//post[contains(contenu, 'Bonjour')]/contenu/text()");
            NodeList postsBonjour = (NodeList) exprBonjour.evaluate(doc, XPathConstants.NODESET);
            for (int i = 0; i < postsBonjour.getLength(); i++) System.out.println("- " + postsBonjour.item(i).getNodeValue());

            System.out.println("\n--- Requête 3 : Commentaires écrits par l'utilisateur 'u2' ---");
            XPathExpression exprCommentsU2 = xpath.compile("//commentaire[auteur='u2']/texte/text()");
            NodeList commentsU2 = (NodeList) exprCommentsU2.evaluate(doc, XPathConstants.NODESET);
            for (int i = 0; i < commentsU2.getLength(); i++) System.out.println("- " + commentsU2.item(i).getNodeValue());

            System.out.println("\n--- Requête 4 : Nombre de posts de l'utilisateur 'u2' ---");
            XPathExpression exprCount = xpath.compile("count(//utilisateur[@id='u2']/posts/post)");
            Double count = (Double) exprCount.evaluate(doc, XPathConstants.NUMBER);
            System.out.println("- u2 a " + count.intValue() + " posts");

            System.out.println("\n--- Requête 5 : Posts avec plus de 3 likes ---");
            XPathExpression exprPopular = xpath.compile("//post[number(likes) > 3]/contenu/text()");
            NodeList popularPosts = (NodeList) exprPopular.evaluate(doc, XPathConstants.NODESET);
            for (int i = 0; i < popularPosts.getLength(); i++) System.out.println("- " + popularPosts.item(i).getNodeValue());

            System.out.println("\n--- Requête 6 : Lister les emails des utilisateurs ---");
            XPathExpression exprEmails = xpath.compile("//utilisateur/email/text()");
            NodeList emails = (NodeList) exprEmails.evaluate(doc, XPathConstants.NODESET);
            for (int i = 0; i < emails.getLength(); i++) System.out.println("- " + emails.item(i).getNodeValue());

        } catch (Exception e) {
            System.out.println("Erreur XPath: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        try {
            // chemins : si tu as mis les fichiers sous src/main/resources, utilise getResource
            // Sinon, si tu as collé reseau_social.xml/xsd à la racine du projet, adapte les chemins.
            File xmlFile;
            File xsdFile;

            // tentative 1 : resources (build/resource)
            InputStream xmlStream = Main.class.getResourceAsStream("/reseau_social.xml");
            InputStream xsdStream = Main.class.getResourceAsStream("/reseau_social.xsd");

            if (xmlStream != null && xsdStream != null) {
                // écrire temporairement en fichier (simple) ou valider depuis stream
                // pour simplicité on créera des fichiers temporaires
                File tempXml = File.createTempFile("rs-", ".xml");
                File tempXsd = File.createTempFile("rs-", ".xsd");
                tempXml.deleteOnExit();
                tempXsd.deleteOnExit();
                java.nio.file.Files.copy(xmlStream, tempXml.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                java.nio.file.Files.copy(xsdStream, tempXsd.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                xmlFile = tempXml;
                xsdFile = tempXsd;
            } else {
                // fallback : fichiers à la racine du projet
                xmlFile = new File("reseau_social.xml");
                xsdFile = new File("reseau_social.xsd");
            }

            System.out.println("Validation du XML avec le XSD...");
            boolean valid = validateXMLSchema(xsdFile, xmlFile);
            if (valid) {
                System.out.println("Validation OK ✅");
            } else {
                System.out.println("Validation échouée ❌");
                return;
            }

            Document doc = loadDocument(xmlFile);
            runXPathQueries(doc);

        } catch (Exception e) {
            System.out.println("Erreur générale: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
