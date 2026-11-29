# UML modeling with MagicDraw

General UML and MagicDraw knowledge for models that JEAF Generator reads. JEAF specific rules are in
[guidelines/common-modeling-guidelines.md](guidelines/common-modeling-guidelines.md) and the how-tos; they win if they
say something different.

MagicDraw belongs to the CATIA Magic (formerly No Magic) products of Dassault Systèmes. JEAF Modeling Assistant supports
MagicDraw 2022x, 2024x and 2026x. The menu paths below were checked against the public MagicDraw documentation of 2022x
Refresh2 and 2024x; each section links to the official page of 2024x for details. If the user works with another
version and a menu isn't where this file says, point to the documentation of their version.

MagicDraw, Teamwork Cloud, CATIA and No Magic are trademarks or registered trademarks of Dassault Systèmes or its
subsidiaries. This skill is not affiliated with or endorsed by Dassault Systèmes.

## Model and diagrams

- The model is what JEAF Generator reads: the elements in the **Containment tree** of the Model Browser (packages,
  classes, interfaces, attributes, operations, relations) with their properties, stereotypes and tagged values.
  Diagrams are only views on the model. Code generation doesn't depend on diagrams.
- An element can be shown in many diagrams or in none. Removing a symbol from a diagram doesn't necessarily delete the
  element, deleting the element (shortcut menu `Delete` in the Containment tree) removes it from the model and from all
  diagrams. Check which of the two a command does before confirming it, especially in shared models.
- Before deleting or moving an element, check where it's used:
  - `Go To` → `Usage in Diagrams` in the shortcut menu of the element (main menu `Analyze` → `Go To` → `Usage in
    Diagrams`) lists the diagrams with a symbol of the element.
  - `Related Elements` → `Used by` in the shortcut menu finds the elements that use it (owning other elements doesn't
    count as usage).
  - JMA offers Usage in Diagrams in its windows as well.
- Official documentation: [Model Browser](https://docs.nomagic.com/spaces/MD2024x/pages/136709204/Model+Browser),
  [Element usage in diagrams](https://docs.nomagic.com/spaces/MD2024x/pages/136712711/Element+usage+in+diagrams),
  [Model analysis](https://docs.nomagic.com/spaces/MD2024x/pages/136712150/Model+analysis).

## Specification window and Properties

- The **Specification window** shows all properties of an element, its applied stereotypes (property `Applied
  Stereotype`), the tagged values (property group **Tags**), the documentation and the relations. Open it with a
  double-click on the element in a diagram or the Model Browser, with **Enter** on a selected symbol, or with
  `Specification` in the shortcut menu.
- The **Properties** tab at the bottom of the Model Browser (`Window` → `Properties`) shows the properties of the
  selected element without opening a window, with tabs such as Element, Symbol and Tags.
- With JMA, the view **JEAF** shows the properties that matter for JEAF in one place.
- Official documentation: [Specification window](https://docs.nomagic.com/spaces/MD2024x/pages/136711525/Specification+window),
  [Properties tab](https://docs.nomagic.com/spaces/MD2024x/pages/136709278/Properties+tab).

## Finding elements

- `Edit` → `Quick Find` (**Ctrl+Alt+F**): finds an element by name and selects it in the Containment tree. Typing the
  first letters of each word of a name is enough.
- `Edit` → `Find` (**Ctrl+Shift+F**): the Find dialog with options, for example to search in properties such as
  `Applied Stereotype`.
- **Ctrl+F** finds symbols in the open diagram only (Find in Diagram).
- Official documentation: [Quick Find dialog](https://docs.nomagic.com/spaces/MD2024x/pages/136709537/Quick+Find+dialog),
  [Find dialog](https://docs.nomagic.com/spaces/MD2024x/pages/136709520/Find+dialog).

## Packages and names

- Packages structure the model and become Java packages, so their names follow Java conventions (lowercase, e.g.
  `com` → `acme` → `accounting`). A package hierarchy is modeled as nested packages.
- Names of classes, interfaces and enumerations in UpperCamelCase, attributes, operations, parameters and association
  ends in lowerCamelCase, enumeration literals as the code expects them (usually UPPER_CASE). Names must be valid Java
  identifiers: no spaces, umlauts or special characters.
- Names must be unique within their namespace (e.g. two attributes of a class, two classes of a package).

## Classes, attributes and operations

- Every attribute, parameter and return value needs a **type**. Select it from the model or the used projects, e.g.
  `String` of the Java profile (JEAF rule 1.5) or own classes and enumerations. Return type `void` is modeled
  explicitly with `void` of the UML standard profile (JEAF rule 1.1).
- **Multiplicity** defines whether a value is optional (`0..1`), mandatory (`1`) or multi-valued (`0..*`, `1..*`).
  Multi-valued attributes and association ends become collections; the collection type follows from `Is Ordered` and
  `Is Unique`. Don't use Java collection classes as types (JEAF rule 1.3).
- **Default values**, **static**, **read only** and **derived** are properties of the attribute.
- **Abstract** classes and operations are marked with `Is Abstract`.
- Exceptions thrown by an operation are its **raised exceptions** (JEAF rule 1.4).
- **Documentation** belongs into the element's documentation, not into comment symbols on diagrams. JEAF Generator uses
  it for Javadoc and OpenAPI descriptions.

## Relations

- **Generalization** (inheritance): arrow with a hollow triangle from the subclass to the superclass. Only within the
  same kind of element (class to class, interface to interface).
- **Interface realization**: dashed arrow with a hollow triangle from the class to the interface.
- **Association**: structural relation between classes. Each end has a role name, a multiplicity and a navigability.
  - Only navigable ends become attributes in the code. Navigable ends need a role name; the arrow points to the class
    the end navigates to.
  - The role name of an end describes the class at that end (e.g. end at `Booking` named `bookings` with multiplicity
    `0..*` in class `Account`).
  - **Composition** (filled diamond at the owner) means the parts belong to the owner and live as long as it does;
    **aggregation** (hollow diamond) is a weaker whole-part relation; without a diamond it's a plain reference.
  - In UML, an association end is owned either by the class at the other end (then it's also an attribute of that
    class) or by the association itself.
- **Attribute vs. association**: use an attribute for simple values (primitive types, enumerations, data types), an
  association for relations to other classes of the model. Both end up as properties of the class.
- **Dependency** (dashed arrow): an element uses another one. Many JMM stereotypes are applied to dependencies, for
  example «ObjectMapping» or the dependencies from an «OpenAPI3Specification» to the packages it contains. The direction
  matters: from the client (the one that uses) to the supplier.
- **Usage** is a dependency with the meaning "requires".

## Enumerations and data types

- An **enumeration** has literals and can also have attributes. In UML, the values of these attributes are slots of
  each literal; JMA's view JEAF changes them directly.
- A **data type** is a type without identity, compared by value. **Primitive types** come from the UML standard
  profile or the Java profile.

## Interfaces and components

- **Interfaces** define operations without implementation, for example services and REST resources in JEAF.
- **Components** structure the system into deployable parts; JEAF uses them for example for JEAF components and
  OpenAPI specifications.

## Profiles, stereotypes and tagged values

- A **profile** extends UML with **stereotypes**. A stereotype applies to certain metaclasses only (e.g. «RESTOperation»
  to operations) and can define tag definitions with a type, a multiplicity and a default. Applied to an element, they
  become **tagged values**.
- Apply a stereotype in one of these ways:
  - in the Specification window: property `Applied Stereotype`, select the stereotypes, `Apply`;
  - `Stereotype` in the shortcut menu of the element;
  - on a diagram, by typing `«Name»` in front of the name of the element (Ctrl+Space shows the completion list).
- Set tagged values in the **Tags** property group of the Specification window (select the tag, then create or edit
  its value). Tags with a multiplicity of at least 1 are created with their default when the stereotype is applied.
- The JEAF Generator Meta Model (JMM) is such a profile, added to a project as a **used project**. Only stereotypes of
  JMM are evaluated by JEAF Generator; e.g. MagicDraw's own «deprecated» is ignored, JEAF uses «JEAFDeprecated».
- Official documentation: [Stereotypes](https://docs.nomagic.com/x/tgwmC), [Tagged values](https://docs.nomagic.com/x/ywwmC).

## Used projects

- A project can use other projects, for example JMM, the Java profile or the models of other teams. Their elements can
  be referenced but are read-only in the using project.
- Used projects are managed in the **Project Usages** dialog (`Options` → `Project Usages`; for Teamwork Cloud projects
  the 2024x documentation also names `Collaborate` → `Project Usages`). There a used project can be changed to another
  version: lock it, select it, `Change version`. Changing the version in a Teamwork Cloud project needs the permission
  to administer resources.
- After a JMM update, JEAF Generator may require a newer version (check 9199).
- Official documentation: [Managing project usages](https://docs.nomagic.com/spaces/MD2024x/pages/136713263/Managing+project+usages),
  [Changing the used project version](https://docs.nomagic.com/spaces/MD2024x/pages/136713287/Changing+the+used+project+version).

## Teamwork Cloud

- Shared models live on **Teamwork Cloud (TWC)**. Elements must be locked before they can be changed: shortcut menu
  `Lock` → `Lock Element for Edit` (or `Lock Elements for Edit Recursively`, `Lock Diagram for Edit`).
- `Collaborate` → `Commit Changes To Server` (**Ctrl+K**) makes the changes visible to others. Keep the locks if you
  continue editing after the commit.
- `Collaborate` → `Update Project` (**Ctrl+U**) gets the changes of others.
- **Branches** separate parallel work, for example per release or per feature: `Collaborate` → `Projects` →
  `Select Branches` → `Edit Branches` creates and opens them. JMA creates branches from trunk in one step and shows the
  branches and their changes.
- `Collaborate` → `Merge From` merges a branch into the opened one.
- Every commit creates a new version of the project. Write commit messages that say what changed in the model.
- Official documentation: [Locking model for edit](https://docs.nomagic.com/spaces/MD2024x/pages/136713141/Locking+model+for+edit),
  [Committing changes](https://docs.nomagic.com/x/7RMmC),
  [Updating changes](https://docs.nomagic.com/spaces/MD2024x/pages/136713205/Updating+changes+from+Teamwork+Cloud),
  [Branching projects](https://docs.nomagic.com/spaces/MD2024x/pages/136713023/Branching+projects),
  [Model merge](https://docs.nomagic.com/spaces/MD2024x/pages/136713397/Model+merge+in+Teamwork+Cloud).

## XMI export for JEAF Generator

- JEAF Generator reads the model as **Eclipse UML2 XMI** export: `File` → `Export To` → `Eclipse UML2 (v2.x) XMI
  File` up to `Eclipse UML2 (v5.x) XMI File`. The export writes one `.uml` file per project and used project into the
  chosen directory.
- Which version of the export (according to the release notes of JEAF Generator 2.0.0):
  - JEAF Generator 2.0.0 and higher reads v2.x to v5.x. For new projects v5.x is recommended, v2.x stays supported.
    Switching an existing project doesn't change the generated code or the performance.
  - The v5.x export keeps sub-packages of UML profiles, the v2.x export flattens them. Stereotypes in sub-packages of
    own profiles then get other qualified names (e.g. `MyProfile::validation::MyStereotype` instead of
    `MyProfile::MyStereotype`), which affects custom templates that refer to them. JMM has no sub-packages and isn't
    affected.
  - JEAF Generator before 2.0.0 needs the v2.x export.
  - Older pages of the documentation (e.g. [guidelines/magic-draw-xmi-export.md](guidelines/magic-draw-xmi-export.md))
    still mention only v2.x.
- With JMA, `Run JEAF Generator` exports the current state of the model (including uncommitted changes) as v2.x and runs
  the Maven builds in one step.
- Details: [guidelines/magic-draw-xmi-export.md](guidelines/magic-draw-xmi-export.md),
  [generator/maven-plugin-configuration.md](generator/maven-plugin-configuration.md),
  [Exporting UML models](https://docs.nomagic.com/spaces/MD2024x/pages/136709489/Exporting+UML+models).

## Good modeling practice

- One concept, one element: reuse existing types instead of creating copies with the same name in other packages.
- Keep diagrams focused on one topic (e.g. one service with its service objects) and readable; the model, not the
  diagram, is complete.
- Document every element that others use: what it means, valid values, examples.
- Model consistently: either primitive types or wrapper types, enumerations for lists of values (JEAF recommendations
  2.2 to 2.5).
- Mark outdated elements with «JEAFDeprecated» and incompatible changes with «BreakingChange» instead of deleting or
  changing them silently; JMA's window Model Lifecycle lists them.
