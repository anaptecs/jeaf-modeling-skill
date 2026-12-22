import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

/**
 * Tests of the model queries, run with the same model as Eclipse UML2 v2.x and v5.x export (see subclasses).
 */
abstract class ModelQueryTest {
  /**
   * @return Directory with the XMI files of the test model.
   */
  abstract File model( );

  String run( boolean pAll, Consumer<ModelQuery> pCommand ) throws Exception {
    ByteArrayOutputStream lBytes = new ByteArrayOutputStream();
    ModelQuery lQuery = new ModelQuery(pAll, 50, new PrintStream(lBytes, true, StandardCharsets.UTF_8));
    assertTrue(lQuery.load(model()));
    pCommand.accept(lQuery);
    return lBytes.toString(StandardCharsets.UTF_8);
  }

  static void assertContains( String pOutput, String pExpected ) {
    assertTrue(pOutput.contains(pExpected), () -> "Expected \"" + pExpected + "\" in:\n" + pOutput);
  }

  @Test
  void infoShowsFilesJmmVersionAndStereotypes( ) throws Exception {
    String lOutput = run(false, ModelQuery::info);
    assertContains(lOutput, "Sample.uml  (");
    assertContains(lOutput, "Java_Library.uml  (0 KB, library)");
    assertContains(lOutput, "JMM.profile.uml  (0 KB, library)");
    assertContains(lOutput, "JMM version: JMM 2.14.0, requires JEAF Generator 1.32.0 or higher");
    assertContains(lOutput, "  Class: 4");
    assertContains(lOutput, "  JMM:RESTOperation: 1");
  }

  @Test
  void findMatchesNamesCaseInsensitiveWithWildcards( ) throws Exception {
    String lOutput = run(false, q -> q.find("*booking*"));
    assertContains(lOutput, "Class  Model::acme::Booking  «ServiceObject»  [cls-booking]");
    assertContains(lOutput, "Class  Model::acme::other::Booking  [cls-other-booking]");
    assertContains(lOutput, "Property  Model::acme::Account::bookings  [att-bookings]");
    assertContains(lOutput, "Parameter  Model::acme::AccountService::book::pBooking  [par-booking]");
  }

  @Test
  void findWithQualifiedPattern( ) throws Exception {
    String lOutput = run(false, q -> q.find("*::other::*"));
    assertContains(lOutput, "Model::acme::other::Booking");
    assertFalse(lOutput.contains("[cls-booking]"));
  }

  @Test
  void librariesOnlyWithAll( ) throws Exception {
    assertContains(run(false, q -> q.find("String")), "Nothing found.");
    assertContains(run(true, q -> q.find("String")), "Class  Java::String  [type-string]");
  }

  @Test
  void showClassWithStereotypesDocumentationAndAttributes( ) throws Exception {
    String lOutput = run(false, q -> q.show("acme::Booking"));
    assertContains(lOutput, "Class Model::acme::Booking");
    assertContains(lOutput, "stereotypes: «ServiceObject»");
    assertContains(lOutput, "A booking on an account.");
    assertContains(lOutput, "amount : BigDecimal [1]");
    assertContains(lOutput, "text : String [0..1]  «Size» {");
    assertContains(lOutput, "min = 1");
    assertContains(lOutput, "max = 50");
  }

  @Test
  void showInterfaceWithOperationsAndTaggedValues( ) throws Exception {
    String lOutput = run(false, q -> q.show("AccountService"));
    assertContains(lOutput, "stereotypes: «RESTResource» {path = /accounts; produces = APPLICATION_JSON}");
    assertContains(lOutput, "book(pBooking : Booking [1]) : Boolean [1]  «RESTOperation» {httpMethods = POST}");
  }

  @Test
  void showGeneralizationAssociationEndAndDependencies( ) throws Exception {
    String lAccount = run(false, q -> q.show("Account"));
    assertContains(lAccount, "specializes: BaseObject");
    assertContains(lAccount, "bookings : Booking [0..*] (association end)");
    String lSpec = run(false, q -> q.show("AccountingAPI"));
    assertContains(lSpec, "«OpenAPI3Specification» {resourceName = accounting.yml}");
    assertContains(lSpec, "Dependency -> Model::acme  [dep-spec]");
  }

  @Test
  void showListsCandidatesOfAmbiguousNamesAndReportsUnknownOnes( ) throws Exception {
    String lAmbiguous = run(false, q -> q.show("Booking"));
    assertContains(lAmbiguous, "2 elements are named Booking.");
    assertContains(lAmbiguous, "[cls-other-booking]");
    assertContains(run(false, q -> q.show("Nope")), "No element Nope found.");
    assertContains(run(false, q -> q.show("cls-other-booking")), "Class Model::acme::other::Booking");
  }

  @Test
  void stereotypeListsElementsWithTaggedValues( ) throws Exception {
    String lOutput = run(false, q -> q.stereotype("«RESTOperation»"));
    assertContains(lOutput, "Operation  Model::acme::AccountService::book  {httpMethods = POST}  [op-book]");
    assertContains(lOutput, "1 element(s) with «RESTOperation»");
    assertContains(run(false, q -> q.stereotype("JMM:Unknown")), "No element with stereotype «Unknown» found.");
  }

  @Test
  void usagesListTypesOfAttributesAndParameters( ) throws Exception {
    String lOutput = run(false, q -> q.usages("acme::Booking"));
    assertContains(lOutput, "2 reference(s) to Class Model::acme::Booking:");
    assertContains(lOutput, "type: Property Model::acme::Account::bookings  [att-bookings]");
    assertContains(lOutput, "type: Parameter Model::acme::AccountService::book::pBooking  [par-booking]");
  }

  @Test
  void loadFailsWithoutXmiFiles( ) throws Exception {
    ModelQuery lQuery = new ModelQuery(false, 50, new PrintStream(new ByteArrayOutputStream(), true, "UTF-8"));
    assertFalse(lQuery.load(new File("src/test/java")));
  }
}
