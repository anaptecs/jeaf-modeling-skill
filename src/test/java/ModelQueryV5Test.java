import java.io.File;

/**
 * Model queries on an Eclipse UML2 (v5.x) XMI export.
 */
class ModelQueryV5Test extends ModelQueryTest {
  @Override
  File model( ) {
    return new File("src/test/resources/model-v5");
  }
}
