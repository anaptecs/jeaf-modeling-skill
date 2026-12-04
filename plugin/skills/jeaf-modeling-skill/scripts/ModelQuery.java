import java.io.File;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Attr;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

/**
 * Read-only queries on a UML model that MagicDraw exported as "Eclipse UML2 XMI File" (v2.x to v5.x).
 *
 * Needs Java 11 or higher and nothing else: java ModelQuery.java <command> [arguments] [options]
 */
public class ModelQuery {
  // XMI namespaces of the Eclipse UML2 exports v2.x / v3.x (XMI 2.1), v4.x (XMI 2.4.1) and v5.x (XMI 2.5).
  static final List<String> XMI_NAMESPACES = Arrays.asList("http://schema.omg.org/spec/XMI/2.1",
      "http://www.omg.org/spec/XMI/20110701", "http://www.omg.org/spec/XMI/20131001", "http://www.omg.org/XMI");

  static final Set<String> STRUCTURAL_NAMESPACES = new LinkedHashSet<>(Arrays.asList(
      "http://www.w3.org/2001/XMLSchema-instance", "http://www.eclipse.org/emf/2002/Ecore"));

  static {
    STRUCTURAL_NAMESPACES.addAll(XMI_NAMESPACES);
  }

  // Default UML types of XMI elements without xmi:type.
  static final Map<String, String> DEFAULT_TYPES = new HashMap<>();

  static {
    DEFAULT_TYPES.put("ownedAttribute", "Property");
    DEFAULT_TYPES.put("ownedEnd", "Property");
    DEFAULT_TYPES.put("ownedOperation", "Operation");
    DEFAULT_TYPES.put("ownedParameter", "Parameter");
    DEFAULT_TYPES.put("ownedLiteral", "EnumerationLiteral");
    DEFAULT_TYPES.put("generalization", "Generalization");
    DEFAULT_TYPES.put("interfaceRealization", "InterfaceRealization");
    DEFAULT_TYPES.put("ownedComment", "Comment");
    DEFAULT_TYPES.put("packageImport", "PackageImport");
    DEFAULT_TYPES.put("profileApplication", "ProfileApplication");
    DEFAULT_TYPES.put("ownedRule", "Constraint");
    DEFAULT_TYPES.put("argument", "InputPin");
    DEFAULT_TYPES.put("result", "OutputPin");
    DEFAULT_TYPES.put("transition", "Transition");
  }

  static final String USAGE = String.join("\n", "Read-only queries on a MagicDraw XMI export (Eclipse UML2 XMI).", "",
      "Usage: java ModelQuery.java <command> [arguments] [options]", "", "Commands:",
      "  info                  model files, JMM version, number of elements and stereotypes",
      "  find <pattern>        elements whose name matches; * and ? as wildcards, case-insensitive,",
      "                        with :: the pattern is matched against the qualified name",
      "  show <element>        details of an element: stereotypes, tagged values, documentation, members",
      "  stereotype <name>     elements with the stereotype, e.g. RESTOperation, with their tagged values",
      "  usages <element>      elements that reference the element (types, generalizations, dependencies)", "",
      "  <element> is a qualified name (Model::pkg::Customer), a simple name or an xmi:id.", "", "Options:",
      "  --dir <directory>     directory with the XMI files (default: current directory)",
      "  --all                 also list elements of profiles and libraries (Java_*.uml, *.profile.uml, ...)",
      "  --limit <n>           maximum number of listed elements (default 50)");

  // ---------------------------------------------------------------------------------------------------------------
  // Model
  // ---------------------------------------------------------------------------------------------------------------

  static class Elem {
    String id;

    String name;

    String type;

    String file;

    boolean library;

    Element node;

    Elem owner;

    List<Elem> members = new ArrayList<>();

    List<Applied> stereotypes = new ArrayList<>();
  }

  static class Applied {
    String profile;

    String name;

    Map<String, List<String>> tags = new LinkedHashMap<>();
  }

  static class Reference {
    Elem from;

    String role;

    Reference( Elem pFrom, String pRole ) {
      from = pFrom;
      role = pRole;
    }
  }

  final Map<String, Elem> byId = new HashMap<>();

  final List<Elem> elements = new ArrayList<>();

  final Map<String, List<Reference>> references = new HashMap<>();

  final List<String[]> files = new ArrayList<>();

  String jmmVersion;

  String minimumGeneratorVersion;

  final boolean all;

  final int limit;

  final PrintStream out;

  ModelQuery( boolean pAll, int pLimit, PrintStream pOut ) {
    all = pAll;
    limit = pLimit;
    out = pOut;
  }

  public static void main( String[] pArgs ) throws Exception {
    PrintStream lOut = new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8);
    List<String> lPositional = new ArrayList<>();
    String lDir = ".";
    boolean lAll = false;
    int lLimit = 50;
    for (int i = 0; i < pArgs.length; i++) {
      if ("--dir".equals(pArgs[i]) && i + 1 < pArgs.length) {
        lDir = pArgs[++i];
      }
      else if ("--limit".equals(pArgs[i]) && i + 1 < pArgs.length) {
        lLimit = Integer.parseInt(pArgs[++i]);
      }
      else if ("--all".equals(pArgs[i])) {
        lAll = true;
      }
      else {
        lPositional.add(pArgs[i]);
      }
    }
    if (lPositional.isEmpty() || lPositional.get(0).equals("help") || lPositional.get(0).equals("--help")) {
      lOut.println(USAGE);
      return;
    }
    String lCommand = lPositional.get(0);
    String lArgument = lPositional.size() > 1 ? String.join(" ", lPositional.subList(1, lPositional.size())) : null;
    if (!lCommand.equals("info") && lArgument == null) {
      System.err.println("Command " + lCommand + " needs an argument.\n\n" + USAGE);
      System.exit(2);
    }
    ModelQuery lQuery = new ModelQuery(lAll, lLimit, lOut);
    if (!lQuery.load(new File(lDir))) {
      System.err.println("No XMI files (*.uml, *.xmi) found in " + new File(lDir).getAbsolutePath()
          + ". Export the model in MagicDraw with File > Export To > Eclipse UML2 (v2.x to v5.x) XMI File,"
          + " or pass --dir.");
      System.exit(1);
    }
    switch (lCommand) {
      case "info":
        lQuery.info();
        break;
      case "find":
        lQuery.find(lArgument);
        break;
      case "show":
        lQuery.show(lArgument);
        break;
      case "stereotype":
        lQuery.stereotype(lArgument);
        break;
      case "usages":
        lQuery.usages(lArgument);
        break;
      default:
        System.err.println("Unknown command " + lCommand + ".\n\n" + USAGE);
        System.exit(2);
    }
  }

  // ---------------------------------------------------------------------------------------------------------------
  // Loading
  // ---------------------------------------------------------------------------------------------------------------

  static boolean isLibraryFile( String pName ) {
    return pName.endsWith(".profile.uml") || pName.startsWith("UML_Standard_Profile") || pName.startsWith("Java_")
        || pName.equals("JEAF_Generator_Metamodel.uml");
  }

  boolean load( File pDir ) throws Exception {
    File[] lFiles = pDir.listFiles(f -> f.isFile() && (f.getName().endsWith(".uml") || f.getName().endsWith(".xmi")));
    if (lFiles == null || lFiles.length == 0) {
      return false;
    }
    Arrays.sort(lFiles, Comparator.comparing(File::getName));
    DocumentBuilderFactory lFactory = DocumentBuilderFactory.newInstance();
    lFactory.setNamespaceAware(true);
    lFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
    List<Element> lApplications = new ArrayList<>();
    for (File lFile : lFiles) {
      boolean lLibrary = isLibraryFile(lFile.getName());
      files.add(new String[] { lFile.getName(), String.valueOf(lFile.length()), lLibrary ? "library" : "model" });
      Element lRoot = lFactory.newDocumentBuilder().parse(lFile).getDocumentElement();
      if (XMI_NAMESPACES.contains(lRoot.getNamespaceURI()) && "XMI".equals(lRoot.getLocalName())) {
        for (Element lChild : children(lRoot)) {
          if (isUml(lChild)) {
            index(lChild, null, lFile.getName(), lLibrary);
          }
          else if (!STRUCTURAL_NAMESPACES.contains(lChild.getNamespaceURI())) {
            lApplications.add(lChild);
          }
        }
      }
      else if (isUml(lRoot)) {
        index(lRoot, null, lFile.getName(), lLibrary);
      }
    }
    for (Element lApplication : lApplications) {
      if ("ModelVersion".equals(lApplication.getLocalName()) && lApplication.hasAttribute("versionName")) {
        jmmVersion = lApplication.getAttribute("versionName");
        minimumGeneratorVersion = lApplication.getAttribute("minimumGeneratorVersion");
      }
      applyStereotype(lApplication);
    }
    for (Elem lElem : elements) {
      collectReferences(lElem);
    }
    return true;
  }

  static boolean isUml( Element pElement ) {
    String lNamespace = pElement.getNamespaceURI();
    return lNamespace != null && lNamespace.startsWith("http://www.eclipse.org/uml2/") && lNamespace.endsWith("/UML");
  }

  static List<Element> children( Element pElement ) {
    List<Element> lResult = new ArrayList<>();
    for (Node lNode = pElement.getFirstChild(); lNode != null; lNode = lNode.getNextSibling()) {
      if (lNode instanceof Element) {
        lResult.add((Element) lNode);
      }
    }
    return lResult;
  }

  static String xmiAttr( Element pElement, String pName ) {
    for (String lNamespace : XMI_NAMESPACES) {
      String lValue = pElement.getAttributeNS(lNamespace, pName);
      if (!lValue.isEmpty()) {
        return lValue;
      }
    }
    return null;
  }

  void index( Element pNode, Elem pOwner, String pFile, boolean pLibrary ) {
    String lId = xmiAttr(pNode, "id");
    Elem lElem = pOwner;
    if (lId != null) {
      lElem = new Elem();
      lElem.id = lId;
      lElem.node = pNode;
      lElem.file = pFile;
      lElem.library = pLibrary;
      lElem.owner = pOwner;
      lElem.name = pNode.hasAttribute("name") ? pNode.getAttribute("name") : null;
      String lType = xmiAttr(pNode, "type");
      if (lType == null && isUml(pNode)) {
        lType = pNode.getLocalName();
      }
      if (lType == null) {
        lType = DEFAULT_TYPES.getOrDefault(pNode.getLocalName(), pNode.getLocalName());
      }
      lElem.type = lType.replaceFirst("^uml:", "");
      byId.put(lId, lElem);
      elements.add(lElem);
      if (pOwner != null) {
        pOwner.members.add(lElem);
      }
    }
    for (Element lChild : children(pNode)) {
      index(lChild, lElem, pFile, pLibrary);
    }
  }

  void applyStereotype( Element pApplication ) {
    Applied lApplied = new Applied();
    lApplied.profile = pApplication.getPrefix();
    lApplied.name = pApplication.getLocalName();
    Elem lBase = null;
    NamedNodeMap lAttributes = pApplication.getAttributes();
    for (int i = 0; i < lAttributes.getLength(); i++) {
      Attr lAttribute = (Attr) lAttributes.item(i);
      String lName = lAttribute.getLocalName() != null ? lAttribute.getLocalName() : lAttribute.getName();
      if (XMI_NAMESPACES.contains(lAttribute.getNamespaceURI()) || "xmlns".equals(lAttribute.getPrefix())) {
        continue;
      }
      if (lName.startsWith("base_")) {
        lBase = byId.get(lAttribute.getValue());
      }
      else {
        lApplied.tags.computeIfAbsent(lName, k -> new ArrayList<>()).add(lAttribute.getValue());
      }
    }
    for (Element lChild : children(pApplication)) {
      String lValue = lChild.hasAttribute("href") ? lChild.getAttribute("href") : lChild.getTextContent().trim();
      lApplied.tags.computeIfAbsent(lChild.getLocalName(), k -> new ArrayList<>()).add(lValue);
    }
    if (lBase != null) {
      lBase.stereotypes.add(lApplied);
      for (Map.Entry<String, List<String>> lTag : lApplied.tags.entrySet()) {
        for (String lValue : lTag.getValue()) {
          for (String lToken : lValue.split("\\s+")) {
            String lId = lToken.substring(lToken.indexOf('#') + 1);
            if (byId.containsKey(lId)) {
              addReference(lId, lBase, "tagged value " + lTag.getKey() + " of «" + lApplied.name + "»");
            }
          }
        }
      }
    }
  }

  void collectReferences( Elem pElem ) {
    NamedNodeMap lAttributes = pElem.node.getAttributes();
    for (int i = 0; i < lAttributes.getLength(); i++) {
      Attr lAttribute = (Attr) lAttributes.item(i);
      String lName = lAttribute.getName();
      if (lAttribute.getNamespaceURI() != null || lName.equals("name") || lName.equals("annotatedElement")
          || lName.equals("clientDependency")) {
        continue;
      }
      for (String lToken : lAttribute.getValue().split("\\s+")) {
        if (byId.containsKey(lToken) && !lToken.equals(pElem.id)) {
          addReference(lToken, pElem, lName);
        }
      }
    }
    for (Element lChild : children(pElem.node)) {
      if (lChild.hasAttribute("href") && xmiAttr(lChild, "id") == null) {
        String lHref = lChild.getAttribute("href");
        String lId = lHref.substring(lHref.indexOf('#') + 1);
        if (byId.containsKey(lId)) {
          addReference(lId, pElem, lChild.getLocalName());
        }
      }
    }
  }

  void addReference( String pTargetId, Elem pFrom, String pRole ) {
    references.computeIfAbsent(pTargetId, k -> new ArrayList<>()).add(new Reference(pFrom, pRole));
  }

  // ---------------------------------------------------------------------------------------------------------------
  // Formatting
  // ---------------------------------------------------------------------------------------------------------------

  static String qualifiedName( Elem pElem ) {
    List<String> lNames = new ArrayList<>();
    for (Elem lElem = pElem; lElem != null; lElem = lElem.owner) {
      if (lElem.name != null && !lElem.name.isEmpty()) {
        lNames.add(0, lElem.name);
      }
      else if (lElem == pElem) {
        lNames.add(0, "<unnamed " + lElem.type + ">");
      }
    }
    return String.join("::", lNames);
  }

  static String stereotypeNames( Elem pElem ) {
    return pElem.stereotypes.stream().map(s -> "«" + s.name + "»").collect(Collectors.joining(" "));
  }

  // Name of a referenced element: attribute with xmi:id or child element with href.
  String typeName( Element pNode ) {
    if (pNode.hasAttribute("type")) {
      return nameOf(pNode.getAttribute("type"));
    }
    for (Element lChild : children(pNode)) {
      if (lChild.getLocalName().equals("type") && lChild.hasAttribute("href")) {
        return nameOf(lChild.getAttribute("href"));
      }
    }
    return null;
  }

  String nameOf( String pReference ) {
    String lId = pReference.substring(pReference.indexOf('#') + 1);
    Elem lElem = byId.get(lId);
    if (lElem != null) {
      return lElem.name != null && !lElem.name.isEmpty() ? lElem.name : "<unnamed " + lElem.type + ">";
    }
    return pReference.contains("#") ? lId : pReference;
  }

  String tagValue( String pValue ) {
    List<String> lParts = new ArrayList<>();
    for (String lToken : pValue.split("\\s+")) {
      String lId = lToken.substring(lToken.indexOf('#') + 1);
      Elem lElem = byId.get(lId);
      lParts.add(lElem != null ? qualifiedName(lElem) : lToken);
    }
    return lParts.size() == 1 && byId.get(pValue.substring(pValue.indexOf('#') + 1)) == null ? pValue
        : String.join(" ", lParts);
  }

  String appliedStereotypes( Elem pElem ) {
    List<String> lResult = new ArrayList<>();
    for (Applied lApplied : pElem.stereotypes) {
      StringBuilder lText = new StringBuilder("«" + lApplied.name + "»");
      if (!lApplied.tags.isEmpty()) {
        lText.append(" {");
        lText.append(lApplied.tags.entrySet().stream()
            .map(e -> e.getKey() + " = "
                + e.getValue().stream().map(this::tagValue).collect(Collectors.joining(", ")))
            .collect(Collectors.joining("; ")));
        lText.append('}');
      }
      lResult.add(lText.toString());
    }
    return String.join(" ", lResult);
  }

  static String multiplicity( Element pNode ) {
    String lLower = null;
    String lUpper = null;
    for (Element lChild : children(pNode)) {
      if (lChild.getLocalName().equals("lowerValue")) {
        lLower = lChild.hasAttribute("value") ? lChild.getAttribute("value") : "0";
      }
      else if (lChild.getLocalName().equals("upperValue")) {
        lUpper = lChild.hasAttribute("value") ? lChild.getAttribute("value") : "0";
      }
    }
    lLower = lLower == null ? "1" : lLower;
    lUpper = lUpper == null ? "1" : lUpper;
    return lLower.equals(lUpper) ? lLower : lLower + ".." + lUpper;
  }

  static String documentation( Elem pElem ) {
    List<String> lBodies = new ArrayList<>();
    for (Element lChild : children(pElem.node)) {
      if (lChild.getLocalName().equals("ownedComment")
          && Arrays.asList(lChild.getAttribute("annotatedElement").split("\\s+")).contains(pElem.id)) {
        String lBody = lChild.getAttribute("body").trim();
        if (lBody.isEmpty()) {
          for (Element lBodyElement : children(lChild)) {
            if (lBodyElement.getLocalName().equals("body")) {
              lBody = lBodyElement.getTextContent().trim();
            }
          }
        }
        if (!lBody.isEmpty()) {
          lBodies.add(lBody);
        }
      }
    }
    return String.join("\n\n", lBodies);
  }

  String defaultValue( Element pNode ) {
    for (Element lChild : children(pNode)) {
      if (lChild.getLocalName().equals("defaultValue")) {
        if (lChild.hasAttribute("instance")) {
          return nameOf(lChild.getAttribute("instance"));
        }
        if (lChild.hasAttribute("value")) {
          return lChild.getAttribute("value");
        }
      }
    }
    return null;
  }

  String member( Elem pElem ) {
    StringBuilder lText = new StringBuilder(pElem.name == null ? "<unnamed>" : pElem.name);
    String lType = typeName(pElem.node);
    if (pElem.type.equals("Property") || pElem.type.equals("Parameter")) {
      lText.append(" : ").append(lType == null ? "<no type>" : lType).append(" [")
          .append(multiplicity(pElem.node)).append(']');
      String lDefault = defaultValue(pElem.node);
      if (lDefault != null) {
        lText.append(" = ").append(lDefault);
      }
      if (pElem.node.hasAttribute("association")) {
        lText.append(" (association end");
        if (pElem.node.hasAttribute("aggregation")) {
          lText.append(", ").append(pElem.node.getAttribute("aggregation"));
        }
        lText.append(')');
      }
      if (pElem.type.equals("Parameter") && pElem.node.hasAttribute("direction")) {
        lText.append(" (").append(pElem.node.getAttribute("direction")).append(')');
      }
    }
    else if (pElem.type.equals("Operation")) {
      List<String> lParameters = new ArrayList<>();
      String lReturn = "<no return type>";
      for (Elem lParameter : pElem.members) {
        if (lParameter.type.equals("Parameter")) {
          if ("return".equals(lParameter.node.getAttribute("direction"))) {
            String lReturnType = typeName(lParameter.node);
            String lReturnStereotypes = appliedStereotypes(lParameter);
            lReturn = (lReturnType == null ? "<no type>" : lReturnType) + " [" + multiplicity(lParameter.node) + "]"
                + (lReturnStereotypes.isEmpty() ? "" : "  " + lReturnStereotypes);
          }
          else {
            lParameters.add(member(lParameter));
          }
        }
      }
      lText.append('(').append(String.join(", ", lParameters)).append(") : ").append(lReturn);
      if (pElem.node.hasAttribute("raisedException")) {
        lText.append(" throws ").append(Arrays.stream(pElem.node.getAttribute("raisedException").split("\\s+"))
            .map(this::nameOf).collect(Collectors.joining(", ")));
      }
    }
    String lStereotypes = appliedStereotypes(pElem);
    if (!lStereotypes.isEmpty()) {
      lText.append("  ").append(lStereotypes);
    }
    return lText.toString();
  }

  void printElemLine( Elem pElem ) {
    String lStereotypes = stereotypeNames(pElem);
    out.println(pElem.type + "  " + qualifiedName(pElem) + (lStereotypes.isEmpty() ? "" : "  " + lStereotypes)
        + "  [" + pElem.id + "]");
  }

  // ---------------------------------------------------------------------------------------------------------------
  // Commands
  // ---------------------------------------------------------------------------------------------------------------

  List<Elem> visible( ) {
    return elements.stream().filter(e -> all || !e.library).collect(Collectors.toList());
  }

  void info( ) {
    out.println("XMI files:");
    for (String[] lFile : files) {
      out.println("  " + lFile[0] + "  (" + Long.parseLong(lFile[1]) / 1024 + " KB, " + lFile[2] + ")");
    }
    out.println();
    out.println("JMM version: " + (jmmVersion == null ? "unknown (no JMM.profile.uml with «ModelVersion»)"
        : jmmVersion + ", requires JEAF Generator " + minimumGeneratorVersion + " or higher"));
    out.println();
    Map<String, Integer> lTypes = new TreeMap<>();
    Map<String, Integer> lStereotypes = new TreeMap<>();
    for (Elem lElem : visible()) {
      if (lElem.name != null && !lElem.name.isEmpty()) {
        lTypes.merge(lElem.type, 1, Integer::sum);
      }
      for (Applied lApplied : lElem.stereotypes) {
        lStereotypes.merge(lApplied.profile + ":" + lApplied.name, 1, Integer::sum);
      }
    }
    out.println("Named elements" + (all ? "" : " (without libraries)") + ":");
    lTypes.forEach(( k, v ) -> out.println("  " + k + ": " + v));
    out.println();
    out.println("Applied stereotypes" + (all ? "" : " (without libraries)") + ":");
    lStereotypes.entrySet().stream().sorted(Map.Entry.<String, Integer> comparingByValue().reversed())
        .forEach(e -> out.println("  " + e.getKey() + ": " + e.getValue()));
  }

  static Pattern glob( String pPattern ) {
    StringBuilder lRegex = new StringBuilder();
    for (char lChar : pPattern.toCharArray()) {
      if (lChar == '*') {
        lRegex.append(".*");
      }
      else if (lChar == '?') {
        lRegex.append('.');
      }
      else {
        lRegex.append(Pattern.quote(String.valueOf(lChar)));
      }
    }
    return Pattern.compile(lRegex.toString(), Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
  }

  void printLimited( List<Elem> pElems ) {
    pElems.sort(Comparator.comparing(ModelQuery::qualifiedName));
    pElems.stream().limit(limit).forEach(this::printElemLine);
    if (pElems.size() > limit) {
      out.println("... " + (pElems.size() - limit) + " more, use --limit to see more");
    }
    if (pElems.isEmpty()) {
      out.println("Nothing found." + (all ? "" : " Elements of profiles and libraries are only searched with --all."));
    }
  }

  void find( String pPattern ) {
    Pattern lPattern = glob(pPattern);
    boolean lQualified = pPattern.contains("::");
    List<Elem> lFound = new ArrayList<>();
    for (Elem lElem : visible()) {
      if (lElem.name != null && !lElem.name.isEmpty()
          && lPattern.matcher(lQualified ? qualifiedName(lElem) : lElem.name).matches()) {
        lFound.add(lElem);
      }
    }
    printLimited(lFound);
  }

  List<Elem> resolve( String pElement ) {
    Elem lById = byId.get(pElement);
    if (lById != null) {
      return Arrays.asList(lById);
    }
    List<Elem> lQualified = new ArrayList<>();
    List<Elem> lSimple = new ArrayList<>();
    for (Elem lElem : elements) {
      if (lElem.name == null) {
        continue;
      }
      String lQualifiedName = qualifiedName(lElem);
      if (lQualifiedName.equals(pElement) || lQualifiedName.endsWith("::" + pElement)) {
        lQualified.add(lElem);
      }
      else if (lElem.name.equals(pElement)) {
        lSimple.add(lElem);
      }
    }
    List<Elem> lResult = lQualified.isEmpty() ? lSimple : lQualified;
    List<Elem> lModel = lResult.stream().filter(e -> !e.library).collect(Collectors.toList());
    return lModel.isEmpty() ? lResult : lModel;
  }

  Elem single( String pElement ) {
    List<Elem> lFound = resolve(pElement);
    if (lFound.isEmpty()) {
      out.println("No element " + pElement + " found. Use find with wildcards, e.g. find \"*" + pElement + "*\".");
      return null;
    }
    if (lFound.size() > 1) {
      out.println(lFound.size() + " elements are named " + pElement + ". Use the qualified name or the xmi:id:");
      printLimited(new ArrayList<>(lFound));
      return null;
    }
    return lFound.get(0);
  }

  void show( String pElement ) {
    Elem lElem = single(pElement);
    if (lElem == null) {
      return;
    }
    out.println(lElem.type + " " + qualifiedName(lElem));
    out.println("  id: " + lElem.id + ", file: " + lElem.file);
    Element lNode = lElem.node;
    if ("true".equals(lNode.getAttribute("isAbstract"))) {
      out.println("  abstract");
    }
    String lStereotypes = appliedStereotypes(lElem);
    if (!lStereotypes.isEmpty()) {
      out.println("  stereotypes: " + lStereotypes);
    }
    if (lElem.type.equals("Property") || lElem.type.equals("Parameter") || lElem.type.equals("Operation")) {
      out.println("  " + member(lElem));
    }
    if (lElem.type.equals("Dependency") || lElem.type.equals("Usage") || lElem.type.equals("Abstraction")
        || lElem.type.equals("Realization")) {
      out.println("  client: " + names(lNode.getAttribute("client")));
      out.println("  supplier: " + names(lNode.getAttribute("supplier")));
    }
    if (lElem.type.equals("Association")) {
      out.println("  member ends: " + Arrays.stream(lNode.getAttribute("memberEnd").split("\\s+")).map(byId::get)
          .filter(e -> e != null).map(e -> qualifiedName(e) + " : " + typeName(e.node) + " [" + multiplicity(e.node)
              + "]")
          .collect(Collectors.joining(", ")));
    }
    String lDocumentation = documentation(lElem);
    if (!lDocumentation.isEmpty()) {
      out.println("  documentation:");
      for (String lLine : lDocumentation.split("\n")) {
        out.println("    " + lLine);
      }
    }
    List<String> lGenerals = new ArrayList<>();
    List<String> lRealized = new ArrayList<>();
    Map<String, List<String>> lMembers = new LinkedHashMap<>();
    for (Elem lMember : lElem.members) {
      if (lMember.type.equals("Generalization")) {
        lGenerals.add(nameOf(lMember.node.hasAttribute("general") ? lMember.node.getAttribute("general")
            : hrefOf(lMember.node, "general")));
      }
      else if (lMember.type.equals("InterfaceRealization")) {
        lRealized.add(nameOf(lMember.node.getAttribute("contract")));
      }
      else if (!lMember.type.equals("Comment") && !lMember.type.equals("PackageImport")
          && !lMember.type.equals("ProfileApplication") && lMember.name != null) {
        String lGroup = lMember.type.equals("Property") ? "attributes"
            : lMember.type.equals("Operation") ? "operations"
                : lMember.type.equals("EnumerationLiteral") ? "literals"
                    : lMember.type.equals("Parameter") ? "parameters" : "owned elements";
        String lLine = lGroup.equals("owned elements")
            ? lMember.type + " " + lMember.name + (lMember.stereotypes.isEmpty() ? "" : "  " + stereotypeNames(lMember))
            : member(lMember);
        lMembers.computeIfAbsent(lGroup, k -> new ArrayList<>()).add(lLine);
      }
    }
    if (!lGenerals.isEmpty()) {
      out.println("  specializes: " + String.join(", ", lGenerals));
    }
    if (!lRealized.isEmpty()) {
      out.println("  realizes: " + String.join(", ", lRealized));
    }
    if (lNode.hasAttribute("clientDependency")) {
      out.println("  outgoing dependencies:");
      for (String lId : lNode.getAttribute("clientDependency").split("\\s+")) {
        Elem lDependency = byId.get(lId);
        if (lDependency != null) {
          out.println("    " + lDependency.type + (lDependency.name != null && !lDependency.name.isEmpty()
              ? " " + lDependency.name : "") + (lDependency.stereotypes.isEmpty() ? ""
                  : " " + stereotypeNames(lDependency))
              + " -> " + names(lDependency.node.getAttribute("supplier")) + "  [" + lDependency.id + "]");
        }
      }
    }
    for (Map.Entry<String, List<String>> lGroup : lMembers.entrySet()) {
      out.println("  " + lGroup.getKey() + ":");
      lGroup.getValue().stream().limit(limit).forEach(l -> out.println("    " + l));
      if (lGroup.getValue().size() > limit) {
        out.println("    ... " + (lGroup.getValue().size() - limit) + " more, use --limit to see more");
      }
    }
  }

  static String hrefOf( Element pNode, String pChild ) {
    for (Element lChild : children(pNode)) {
      if (lChild.getLocalName().equals(pChild) && lChild.hasAttribute("href")) {
        return lChild.getAttribute("href");
      }
    }
    return "";
  }

  String names( String pIds ) {
    if (pIds == null || pIds.isEmpty()) {
      return "-";
    }
    return Arrays.stream(pIds.split("\\s+")).map(id -> byId.containsKey(id) ? qualifiedName(byId.get(id)) : id)
        .collect(Collectors.joining(", "));
  }

  void stereotype( String pName ) {
    String lName = pName.replaceAll("[«»<>]", "");
    lName = lName.contains(":") ? lName.substring(lName.indexOf(':') + 1) : lName;
    List<Elem> lFound = new ArrayList<>();
    for (Elem lElem : visible()) {
      for (Applied lApplied : lElem.stereotypes) {
        if (lApplied.name.equalsIgnoreCase(lName)) {
          lFound.add(lElem);
          break;
        }
      }
    }
    lFound.sort(Comparator.comparing(ModelQuery::qualifiedName));
    for (Elem lElem : lFound.subList(0, Math.min(limit, lFound.size()))) {
      String lFinal = lName;
      String lTags = lElem.stereotypes.stream().filter(a -> a.name.equalsIgnoreCase(lFinal)).findFirst()
          .map(a -> a.tags.entrySet().stream()
              .map(e -> e.getKey() + " = " + e.getValue().stream().map(this::tagValue).collect(Collectors.joining(", ")))
              .collect(Collectors.joining("; ")))
          .orElse("");
      out.println(lElem.type + "  " + qualifiedName(lElem) + (lTags.isEmpty() ? "" : "  {" + lTags + "}") + "  ["
          + lElem.id + "]");
    }
    if (lFound.size() > limit) {
      out.println("... " + (lFound.size() - limit) + " more, use --limit to see more");
    }
    if (lFound.isEmpty()) {
      out.println("No element with stereotype «" + lName + "» found."
          + (all ? "" : " Elements of profiles and libraries are only searched with --all."));
    }
    else {
      out.println(lFound.size() + " element(s) with «" + lName + "»");
    }
  }

  void usages( String pElement ) {
    Elem lElem = single(pElement);
    if (lElem == null) {
      return;
    }
    List<Reference> lReferences = new ArrayList<>(references.getOrDefault(lElem.id, new ArrayList<>()));
    lReferences.removeIf(r -> !all && r.from.library);
    out.println(lReferences.size() + " reference(s) to " + lElem.type + " " + qualifiedName(lElem) + ":");
    lReferences.sort(Comparator.comparing(( Reference r ) -> r.role).thenComparing(r -> qualifiedName(r.from)));
    for (Reference lReference : lReferences.subList(0, Math.min(limit, lReferences.size()))) {
      Elem lFrom = lReference.from;
      String lContext = lFrom.name == null || lFrom.name.isEmpty()
          ? lFrom.type + " of " + (lFrom.owner != null ? lFrom.owner.type + " " + qualifiedName(lFrom.owner) : "?")
          : lFrom.type + " " + qualifiedName(lFrom);
      if (lFrom.type.equals("Dependency") || lFrom.type.equals("Usage") || lFrom.type.equals("Abstraction")) {
        lContext += " (" + stereotypeNames(lFrom) + " " + names(lFrom.node.getAttribute("client")) + " -> "
            + names(lFrom.node.getAttribute("supplier")) + ")";
      }
      out.println("  " + lReference.role + ": " + lContext.replaceAll("\\s+", " ") + "  [" + lFrom.id + "]");
    }
    if (lReferences.size() > limit) {
      out.println("  ... " + (lReferences.size() - limit) + " more, use --limit to see more");
    }
  }
}
