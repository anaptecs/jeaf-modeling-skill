import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GenerateReferencesTest {
  static final String PAGE_URL = "/uml-modeling-guide/how-tos/how-to-model-pojos";

  static final String PAGE = "how-tos/how-to-model-pojos.md";

  GenerateReferences generator;

  @BeforeEach
  void setUp( ) {
    generator = new GenerateReferences(Path.of("website"), Path.of("JMM.profile.uml"), Path.of("messages.xml"),
        Path.of("references"));
    generator.linkMap.put("/uml-modeling-guide/jmm/POJO", "jmm/POJO.md");
    generator.linkMap.put("/uml-modeling-guide/common-modeling-guidelines", "guidelines/common-modeling-guidelines.md");
  }

  @Test
  void siteLinksToBundledPagesBecomeRelative( ) {
    assertEquals("../jmm/POJO.md", generator.resolveLink("/uml-modeling-guide/jmm/POJO/", PAGE_URL, PAGE));
    assertEquals("../guidelines/common-modeling-guidelines.md#mandatory-rules",
        generator.resolveLink("../../common-modeling-guidelines#mandatory-rules", PAGE_URL, PAGE));
    assertEquals("../jmm/index.md", generator.resolveLink("/uml-modeling-guide/jmm/stereotypes-for-x", PAGE_URL, PAGE));
  }

  @Test
  void otherLinksPointToTheWebsiteOrStayUnchanged( ) {
    assertEquals("https://www.jeaf-generator.io/developer-guide/code-for-pojos#builder",
        generator.resolveLink("/developer-guide/code-for-pojos/#builder", PAGE_URL, PAGE));
    assertEquals("https://openjdk.org/", generator.resolveLink("https://openjdk.org/", PAGE_URL, PAGE));
    assertEquals("#example", generator.resolveLink("#example", PAGE_URL, PAGE));
  }

  @Test
  void imagesBecomeLinksAndBadgesAreRemoved( ) {
    String lConverted = generator.convertMarkdown(String.join("\n",
        "![Maven Central](https://img.shields.io/maven-central/v/x)", "![POJOs](/images/pojos.png)",
        "<img src=\"/images/jma.png\" alt=\"Menu JEAF\" width=\"10\">"), PAGE_URL, PAGE);
    assertFalse(lConverted.contains("shields.io"));
    assertTrue(lConverted.contains("*(Image: [POJOs](https://www.jeaf-generator.io/images/pojos.png))*"));
    assertTrue(lConverted.contains("*(Image: [Menu JEAF](https://www.jeaf-generator.io/images/jma.png))*"));
  }

  @Test
  void htmlIsConvertedOutsideOfCodeBlocks( ) {
    String lConverted = generator.convertMarkdown(String.join("\n", "| a<br>b | <code>x</code> |", "<br>",
        "<i>note</i> <a href=\"https://example.org\" target=\"_blank\">site</a>", "```xml", "<dependency><br>", "```"),
        PAGE_URL, PAGE);
    assertTrue(lConverted.contains("| a b | `x` |"));
    assertTrue(lConverted.contains("*note* [site](https://example.org)"));
    assertTrue(lConverted.contains("<dependency><br>"));
  }

  @Test
  void pageGetsSourceLineAfterTheHeading( ) {
    String lPage = generator.convertPage("---\ntitle: \"Guide\"\nsubtitle: \"POJOs\"\n---\n\nText", PAGE_URL, PAGE);
    assertTrue(lPage.contains("# POJOs\n\n> Source: https://www.jeaf-generator.io" + PAGE_URL + "\n\nText"));
    String lWithHeading = generator.convertPage("---\ntitle: \"Guide\"\n---\n# How to model POJOs\nText", PAGE_URL, PAGE);
    assertTrue(lWithHeading.contains("# How to model POJOs\n\n> Source: "));
  }

  @Test
  void excludedSectionsLinesAndReplacementsAreRemoved( ) {
    String lFiltered = GenerateReferences.filterPage("uml-modeling-guide/how-tos/how-to-model-rest-service-apis.md",
        String.join("\r\n", "# REST", "## How to model Service Interfaces", "Interfaces", "## How to model Service Objects",
            "Service objects", "### Details", "More", "## How to model Enumerations", "Enumerations"));
    assertEquals("# REST\n## How to model Service Interfaces\nInterfaces\n## How to model Enumerations\nEnumerations\n",
        lFiltered);
    String lValidation = GenerateReferences.filterPage("uml-modeling-guide/jmm/stereotypes-for-java-bean-validation.md",
        String.join("\n", "| `«Size»`, `«Null»`, `«NotNull»` |", "| `severity` | `Severity` |", "| `errorCode` | `int` |",
            "| `min` | `int` |"));
    assertEquals("| `«Size»`, `«NotNull»` |\n| `min` | `int` |\n", lValidation);
    assertEquals("for stereotype `«POJO»`.",
        GenerateReferences.applyGlobalReplacements("for stereotypes `«POJO»` and `«ServiceObject»`."));
  }

  @Test
  void linksToExcludedContentBecomeText( ) {
    String lConverted = generator.convertMarkdown(String.join("\n", "See [«ServiceObject»](/uml-modeling-guide/jmm/ServiceObject).",
        "- [How to model Domain Objects](/uml-modeling-guide/how-tos/how-to-model-domain-objects)", "- [«POJO»](/uml-modeling-guide/jmm/POJO/)"),
        PAGE_URL, PAGE);
    assertEquals("See «ServiceObject».\n- [«POJO»](../jmm/POJO.md)\n", lConverted);
  }
}
