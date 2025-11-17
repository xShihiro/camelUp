package cameldown.camelup.interfacedefinition.game;

import com.sun.codemodel.JCodeModel;
import lombok.SneakyThrows;
import org.jsonschema2pojo.*;
import org.jsonschema2pojo.rules.RuleFactory;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tool to generate DTO's using json schemas. Can be executed on demand (schema change).
 * Generated Objects will be initially used get quickly started, but can be modified afterward.
 * To create a new Schema, put the json schema files in /resources/game/schema/<version>, while <version>
 * defines your version f.e. "v2".
 * Run {@link SchemaObjectsGenerator} with the version as argument and the generated class files be put in
 * cameldown.camelup.interfacedefinition.game.<version>>
 */
public class SchemaObjectsGenerator {
    public static void main(final String[] args) {
        if (args.length < 1) {
            throw new IllegalArgumentException("You must provide a version as argument f.e. v1");
        }
        new SchemaObjectsGenerator().start(args[0]);
    }

    /**
     * Iterates over the /resources/game/schema/<version> folder to load and convert
     * json schema to java objects.
     *
     * @param version version
     */
    @SneakyThrows
    public void start(final String version) {
        final String packageName = this.getClass().getPackageName() + "." + version;
        final var base = Path.of("camelup", "interface-definition", "src", "main");
        final var resources = base.resolve(Path.of("resources", "game/schema", version));

        final File outputDirectory = base.resolve("java").toFile();
        outputDirectory.mkdirs();

        final var converter = new SchemaObjectsGenerator();

        Files.list(resources)
            .filter(file -> !Files.isDirectory(file))
            .forEach(filePath ->
            {
                try {
                    final var javaClassName = filePath.getFileName().toString().replace(".json", "");
                    converter.convertJsonToJavaClass(filePath.toUri().toURL(), outputDirectory, packageName, javaClassName);
                } catch (final Exception e) {
                    throw new RuntimeException("Error during file processing: " + filePath.getFileName().toString(), e);
                }
            });
    }

    private void convertJsonToJavaClass(final URL inputJsonUrl, final File outputJavaClassDirectory, final String packageName, final String javaClassName) throws IOException {
        final JCodeModel jcodeModel = new JCodeModel();

        final GenerationConfig config = new DefaultGenerationConfig() {

            @Override
            public boolean isIncludeSetters() {
                return false;
            }

            @Override
            public boolean isIncludeAdditionalProperties() {
                return false;
            }

            @Override
            public SourceType getSourceType() {
                return SourceType.JSONSCHEMA;
            }

            @Override
            public AnnotationStyle getAnnotationStyle() {
                return AnnotationStyle.GSON;
            }

            @Override
            public boolean isIncludeJsr303Annotations() {
                return true;
            }

            @Override
            public boolean isUseJakartaValidation() {
                return true;
            }

            @Override
            public boolean isGenerateBuilders() {
                return true;
            }

            @Override
            public boolean isUseInnerClassBuilders() {
                return true;
            }

        };

        final SchemaMapper mapper = new SchemaMapper(new RuleFactory(config, new GsonAnnotator(config), new SchemaStore()), new SchemaGenerator());
        mapper.generate(jcodeModel, javaClassName, packageName, inputJsonUrl);
        jcodeModel.build(outputJavaClassDirectory);
    }
}
