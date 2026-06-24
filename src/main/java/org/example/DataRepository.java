package org.example;

import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.sql.*;

public class DataRepository {

    private final Connection connection;

    public DataRepository(Connection connection) {
        this.connection = connection;
    }
    public long insertData(String dateAndTime, String dateId, String newsItemId) throws Exception {

        String checkSql = "SELECT COUNT(*) FROM data WHERE news_item_id = ?";
        PreparedStatement checkStatement = connection.prepareStatement(checkSql);
        checkStatement.setString(1, newsItemId);

        ResultSet checkResult = checkStatement.executeQuery();

        if (checkResult.next() && checkResult.getInt(1) > 0) {
            throw new RuntimeException("Duplicate NewsItemId: " + newsItemId);
        }

        checkResult.close();
        checkStatement.close();

        String sql = "INSERT INTO data (date_and_time, date_id, news_item_id) VALUES (?, ?, ?)";

        PreparedStatement statement =
                connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

        statement.setString(1, dateAndTime);

        if (dateId != null && !dateId.isEmpty()) {
            statement.setLong(2, Long.parseLong(dateId));
        } else {
            statement.setNull(2, java.sql.Types.BIGINT);
        }

        statement.setString(3, newsItemId);

        statement.executeUpdate();

        ResultSet keys = statement.getGeneratedKeys();

        long id = 0;
        if (keys.next()) {
            id = keys.getLong(1);
        }

        keys.close();
        statement.close();

        return id;
    }
    public long insertDescriptiveMetadata(long dataId, String dateLineDate) throws Exception {

        String sql =
                "INSERT INTO descriptive_metadata (data_id, date_line_date) VALUES (?, ?)";

        PreparedStatement ps =
                connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

        ps.setLong(1, dataId);

        if (dateLineDate != null && !dateLineDate.isEmpty()) {
            ps.setLong(2, Long.parseLong(dateLineDate));
        } else {
            ps.setNull(2, Types.BIGINT);
        }

        ps.executeUpdate();

        ResultSet rs = ps.getGeneratedKeys();
        long id = 0;
        if (rs.next()) {
            id = rs.getLong(1);
        }
        rs.close();
        ps.close();
        return id;
    }
    public long insertArticle(
            long dataId,
            String headline,
            String subHeadline,
            String byLine,
            String author,
            String info,
            String endOfStory,
            String colourR,
            String colourG,
            String colourB
    ) throws Exception {

        String sql =
                "INSERT INTO article " +
                        "(date_id, headline, sub_headline, byline, author, info, end_of_story, colour_r, colour_g, colour_b) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        PreparedStatement ps =
                connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

        ps.setLong(1, dataId);
        ps.setString(2, headline);
        ps.setString(3, subHeadline);
        ps.setString(4, byLine);
        ps.setString(5, author);
        ps.setString(6, info);
        ps.setBoolean(7, "true".equalsIgnoreCase(endOfStory));

        if (colourR != null && !colourR.isEmpty())
            ps.setInt(8, (int) Double.parseDouble(colourR));
        else
            ps.setNull(8, Types.INTEGER);

        if (colourG != null && !colourG.isEmpty())
            ps.setInt(9, (int) Double.parseDouble(colourG));
        else
            ps.setNull(9, Types.INTEGER);

        if (colourB != null && !colourB.isEmpty())
            ps.setInt(10, (int) Double.parseDouble(colourB));
        else
            ps.setNull(10, Types.INTEGER);

        ps.executeUpdate();

        ResultSet rs = ps.getGeneratedKeys();

        long articleId = 0;
        if (rs.next()) {
            articleId = rs.getLong(1);
        }

        rs.close();
        ps.close();

        return articleId;
    }
    public void insertProperties(long descriptiveMetadataId, NodeList properties) throws Exception {

        String sql =
                "INSERT INTO property " +
                        "(parent_type, parent_id, formal_name, value_ref, property_value) " +
                        "VALUES (?, ?, ?, ?, ?)";

        PreparedStatement ps = connection.prepareStatement(sql);

        for (int i = 0; i < properties.getLength(); i++) {

            Element property = (Element) properties.item(i);

            ps.setString(1, "data_metadata");
            ps.setLong(2, descriptiveMetadataId);
            ps.setString(3, property.getAttribute("FormalName"));
            ps.setString(4, property.getAttribute("ValueRef"));
            ps.setString(5, property.getAttribute("Value"));

            ps.executeUpdate();
        }

        ps.close();
    }
    public void insertParagraphs(long articleId, NodeList paragraphs) throws Exception {

        String sql =
                "INSERT INTO article_paragraph (article_id, paragraph_order, paragraph_text) VALUES (?, ?, ?)";

        PreparedStatement ps = connection.prepareStatement(sql);

        for (int i = 0; i < paragraphs.getLength(); i++) {

            String text = paragraphs.item(i).getTextContent().trim();

            ps.setLong(1, articleId);
            ps.setInt(2, i + 1);
            ps.setString(3, text);

            ps.executeUpdate();
        }

        ps.close();
    }
    public void insertNewsComponents(long articleId, NodeList newsComponents) throws Exception {

        String sql =
                "INSERT INTO news_component (article_id, essential, equivalents_list, caption, photo_credits, photo_agency, image_id) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)";

        PreparedStatement ps = connection.prepareStatement(sql);

        for (int i = 0; i < newsComponents.getLength(); i++) {

            Element nc = (Element) newsComponents.item(i);

            String caption = "";
            String photoCredit = "";
            String photoAgency = "";
            String imageId = "";

            NodeList captionList = nc.getElementsByTagName("Caption");
            if (captionList.getLength() > 0)
                caption = captionList.item(0).getTextContent().trim();

            NodeList photoCreditList = nc.getElementsByTagName("PhotoCredit");
            if (photoCreditList.getLength() > 0)
                photoCredit = photoCreditList.item(0).getTextContent().trim();

            NodeList photoAgencyList = nc.getElementsByTagName("PhotoAgency");
            if (photoAgencyList.getLength() > 0)
                photoAgency = photoAgencyList.item(0).getTextContent().trim();

            NodeList imageList = nc.getElementsByTagName("Image");
            if (imageList.getLength() > 0)
                imageId = ((Element) imageList.item(0)).getAttribute("ID");

            ps.setLong(1, articleId);
            ps.setString(2, nc.getAttribute("Essential"));
            ps.setString(3, nc.getAttribute("EquivalentsList"));
            ps.setString(4, caption);
            ps.setString(5, photoCredit);
            ps.setString(6, photoAgency);
            ps.setString(7, imageId);

            ps.executeUpdate();
        }

        ps.close();
    }
    public void insertDocumentFiles(long dataId, long articleId, NodeList pagePdfList, NodeList articlePdfList) throws Exception {

        String sql =
                "INSERT INTO document_file (data_id, article_id, file_type, href, size_in_bytes, creation_time) " +
                        "VALUES (?, ?, ?, ?, ?, ?)";

        PreparedStatement ps = connection.prepareStatement(sql);

        // PAGE PDF
        for (int i = 0; i < pagePdfList.getLength(); i++) {

            Element e = (Element) pagePdfList.item(i);

            String size = "";
            NodeList sizeList = e.getElementsByTagName("SizeInBytes");
            if (sizeList.getLength() > 0)
                size = sizeList.item(0).getTextContent().trim();

            ps.setLong(1, dataId);
            ps.setLong(2, articleId);
            ps.setString(3, "page_pdf");
            ps.setString(4, e.getAttribute("Href"));
            ps.setLong(5, size.isEmpty() ? 0 : Long.parseLong(size));
            ps.setString(6, e.getAttribute("CreationTime"));

            ps.executeUpdate();
        }

        // ARTICLE PDF
        for (int i = 0; i < articlePdfList.getLength(); i++) {

            Element e = (Element) articlePdfList.item(i);

            String size = "";
            NodeList sizeList = e.getElementsByTagName("SizeInBytes");
            if (sizeList.getLength() > 0)
                size = sizeList.item(0).getTextContent().trim();

            ps.setLong(1, dataId);
            ps.setLong(2, articleId);
            ps.setString(3, "article_pdf");
            ps.setString(4, e.getAttribute("Href"));
            ps.setLong(5, size.isEmpty() ? 0 : Long.parseLong(size));
            ps.setString(6, e.getAttribute("CreationTime"));

            ps.executeUpdate();
        }

        ps.close();
    }

}