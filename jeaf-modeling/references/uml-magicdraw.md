# UML modeling with MagicDraw

General UML and MagicDraw knowledge for models that JEAF Generator reads. JEAF specific rules are in
[guidelines/common-modeling-guidelines.md](guidelines/common-modeling-guidelines.md) and the how-tos; they win if they
say something different.

MagicDraw is also sold as Cameo Systems Modeler and is part of the CATIA Magic / No Magic product family of Dassault
Systèmes. JEAF Modeling Assistant supports MagicDraw 2022x, 2024x and 2026x. Menu names change slightly between
versions.

MagicDraw, Cameo, Teamwork Cloud, CATIA and No Magic are trademarks or registered trademarks of Dassault Systèmes or
its subsidiaries. This skill is not affiliated with or endorsed by Dassault Systèmes.

## Model and diagrams

- The model is what JEAF Generator reads: the elements in the **containment tree** (packages, classes, interfaces,
  attributes, operations, relations) with their properties, stereotypes and tagged values. Diagrams are only views on
  the model. Code generation doesn't depend on diagrams.
- An element can be shown in many diagrams or in none. Removing a symbol from a diagram doesn't delete the element;
  deleting the element from the model removes it from all diagrams. Check which of the two a command does before
  confirming it, especially in shared models.
- Before deleting or moving an element, check where it's used: MagicDraw's `Go To` → `Usage in Diagrams` and the
  related elements of the element (for example `Used By`). JMA offers Usage in Diagrams in its windows as well.
- The **Specification window** (double-click an element in the containment tree) shows all properties, the applied
  stereotypes and their tagged values (section **Tags**), the documentation and the relations. The **Properties panel**
  below the containment tree shows the most important ones. With JMA, the view **JEAF** shows the properties that matter
  for JEAF in one place.
- Use **Find** in MagicDraw to search elements by name; the containment tree has a quick filter as well.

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
- **Default values** are set in the attribute's specification (Default Value).
- **Static**, **read only** (final) and **derived** are properties of the attribute.
- **Abstract** classes and operations are marked with `Is Abstract`.
- Exceptions thrown by an operation are listed in the operation's **Raised Exception** (JEAF rule 1.4).
- **Documentation** belongs into the element's Documentation field, not into comment symbols on diagrams. JEAF
  Generator uses it for Javadoc and OpenAPI descriptions.

## Relations

- **Generalization** (inheritance): arrow with a hollow triangle from the subclass to the superclass. Only within the
  same kind of element (class to class, interface to interface).
- **Interface realization**: dashed arrow with a hollow triangle from the class to the interface.
- **Association**: structural relation between classes. Each end has a role name, a multiplicity and a navigability.
  - Only navigable ends become attributes in the code. Navigable ends need a role name; a navigable end has an arrow
    pointing to the class it navigates to.
  - The role name of an end is named after the class at that end (e.g. end at `Booking` named `bookings` with
    multiplicity `0..*` in class `Account`).
  - **Composition** (filled diamond at the owner) means the parts belong to the owner and live as long as it does;
    **aggregation** (hollow diamond) is a weaker whole-part relation; without a diamond it's a plain reference.
  - An association end can be owned by the class or by the association. MagicDraw shows ends owned by the class as
    attributes of the class as well.
- **Attribute vs. association**: use an attribute for simple values (primitive types, enumerations, data types), an
  association for relations to other classes of the model. Both end up as properties of the class.
- **Dependency** (dashed arrow): a class, component or package uses another element. Many JMM stereotypes are applied
  to dependencies, for example «ObjectMapping» or the dependencies from an «OpenAPI3Specification» to the packages it
  contains. The direction matters: from the client (the one that uses) to the supplier.
- **Usage** is a dependency with the meaning "requires".

## Enumerations and data types

- An **enumeration** has literals and can also have attributes; the values of attributes per literal are set as slots
  of the literal (JMA's view JEAF changes them directly).
- A **data type** is a type without identity, compared by value. **Primitive types** come from the UML standard
  profile or the Java profile.

## Interfaces and components

- **Interfaces** define operations without implementation, for example services and REST resources in JEAF.
- **Components** structure the system into deployable parts; JEAF uses them for example for JEAF components and
  OpenAPI specifications.

## Profiles, stereotypes and tagged values

- A **profile** extends UML with **stereotypes**. A stereotype applies to certain metaclasses only (e.g. «RESTOperation»
  to operations) and can define **tagged values** (tags) with a type, a multiplicity and a default.
- Apply a stereotype in the element's specification (Applied Stereotype) or in the context menu of the element.
  Set its tagged values in the section **Tags** of the Specification window. A tag that isn't set uses its default.
- The JEAF Generator Meta Model (JMM) is such a profile. It's added to a project as a **used project** (module). Only
  stereotypes of JMM are evaluated by JEAF Generator; e.g. MagicDraw's own «deprecated» is ignored, JEAF uses
  «JEAFDeprecated».
- Applying a stereotype to the wrong kind of element isn't possible in MagicDraw; if a JMM stereotype is missing in the
  list, it doesn't apply to that metaclass.

## Used projects

- A project can use other projects (modules), for example JMM, the Java profile or the models of other teams. Their
  elements can be referenced but are read-only in the using project.
- Used projects have versions. Updating a used project to a newer version (e.g. a newer JMM) is done in the project
  usages of MagicDraw. After a JMM update, JEAF Generator may require a newer version (check 9199).

## Teamwork Cloud

- Shared models live on **Teamwork Cloud (TWC)**. Elements must be **locked** before they can be changed; changes become
  visible to others with **commit**. Update the project regularly to get the changes of others.
- **Branches** separate parallel work, for example per release or per feature; they are merged back with MagicDraw's
  merge. JMA creates branches from trunk in one step and shows the branches and their changes.
- Every commit creates a new version of the project. Write commit messages that say what changed in the model.

## XMI export for JEAF Generator

- JEAF Generator reads the model as **Eclipse UML2 (v2.x) XMI** export: `File` → `Export To` → `Eclipse UML2 (v2.x)
  XMI File`. The export writes one file per project and used project into the chosen directory.
- With JMA, `Run JEAF Generator` exports the current state of the model (including uncommitted changes) and runs the
  Maven builds in one step.
- Details: [guidelines/magic-draw-xmi-export.md](guidelines/magic-draw-xmi-export.md),
  [generator/maven-plugin-configuration.md](generator/maven-plugin-configuration.md).

## Good modeling practice

- One concept, one element: reuse existing types instead of creating copies with the same name in other packages.
- Keep diagrams focused on one topic (e.g. one service with its service objects) and readable; the model, not the
  diagram, is complete.
- Document every element that others use: what it means, valid values, examples.
- Model consistently: either primitive types or wrapper types, enumerations for lists of values (JEAF recommendations
  2.2 to 2.5).
- Mark outdated elements with «JEAFDeprecated» and incompatible changes with «BreakingChange» instead of deleting or
  changing them silently; JMA's window Model Lifecycle lists them.
