package org.example;
import org.eclipse.jetty.xml.XmlParser;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.sql.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class XmlProcessorService {

    private static final Logger logger =
            LogManager.getLogger(XmlProcessorService.class);

    public void process(InputStream inputStream) throws Exception {

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(inputStream);

        try (Connection connection = ConnectionDB.getConnection()) {

            DataRepository repo = new DataRepository(connection);

            long dataId = repo.insertData(
                    getTagValue(document, "DateAndTime"),
                    getTagValue(document, "DateId"),
                    getTagValue(document, "NewsItemId")
            );

            long metaId = repo.insertDescriptiveMetadata(
                    dataId,
                    getTagValue(document, "DateLineDate")
            );

            NodeList properties = document.getElementsByTagName("Property");
            repo.insertProperties(metaId, properties);

            long articleId = repo.insertArticle(
                    dataId,
                    getTagValue(document, "HeadLine"),
                    getTagValue(document, "SubHeadLine"),
                    getTagValue(document, "ByLine"),
                    getTagValue(document, "Author"),
                    getTagValue(document, "info"),
                    getTagValue(document, "EndOfStory"),
                    null,
                    null,
                    null
            );

            repo.insertParagraphs(articleId, document.getElementsByTagName("P"));

            repo.insertNewsComponents(articleId, document.getElementsByTagName("NewsComponent"));

            repo.insertDocumentFiles(
                    dataId,
                    articleId,
                    document.getElementsByTagName("PagePDF"),
                    document.getElementsByTagName("ArticlePDF")
            );
        }
    }

    private static String getTagValue(Document document, String tagName) {
        NodeList nodeList = document.getElementsByTagName(tagName);
        if (nodeList.getLength() > 0 && nodeList.item(0) != null) {
            return nodeList.item(0).getTextContent().trim();
        }
        return "";
    }
}