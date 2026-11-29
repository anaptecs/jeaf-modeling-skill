import java.io.File;

/**
 * Model queries on an Eclipse UML2 (v2.x) XMI export.
 */
class ModelQueryV2Test extends ModelQueryTest {
  @Override
  File model( ) {
    return new File("src/test/resources/model");
  }
}
