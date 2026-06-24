package org.example;
import org.glassfish.jersey.media.multipart.FormDataBodyPart;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;
import org.w3c.dom.Document;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;


@Path("/upload")
public class UploadResource {
    private final XmlProcessorService service;

    public UploadResource(XmlProcessorService service) {
        this.service = service;
    }
    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public Response upload(@FormDataParam("file") InputStream inputStream) {

        try (InputStream in = inputStream) {

            service.process(in);

            return Response.ok("File processed successfully").build();

        } catch (Exception e) {
            return Response.status(500)
                    .entity("Processing failed: " + e.getMessage())
                    .build();
        }
    }
}




