package org.example;
import io.dropwizard.Application;
import io.dropwizard.forms.MultiPartBundle;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;
import org.eclipse.jetty.servlets.CrossOriginFilter;
import javax.servlet.DispatcherType;
import java.util.EnumSet;
import javax.servlet.FilterRegistration.Dynamic;
public class MyApplication extends Application<MyConfiguration> {

    public static void main(String[] args) throws Exception {
        new MyApplication().run(args);
    }

    @Override
    public void initialize(Bootstrap<MyConfiguration> bootstrap) {
        bootstrap.addBundle(new MultiPartBundle());
    }

    @Override
    public void run(MyConfiguration configuration,
                    Environment environment) {

        XmlProcessorService service = new XmlProcessorService();
        environment.jersey().register(new UploadResource(service));
        Dynamic filter = environment.servlets()
                .addFilter("CORS", CrossOriginFilter.class);

        filter.addMappingForUrlPatterns(
                EnumSet.allOf(DispatcherType.class),
                true,
                "/*"
        );
        filter.setInitParameter("allowedOrigins", "*");
        filter.setInitParameter("allowedMethods", "GET,POST,PUT,DELETE,OPTIONS");
        filter.setInitParameter("allowedHeaders", "Content-Type,Authorization");

    }
}