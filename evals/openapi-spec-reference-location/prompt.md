---
tags: [skill-creator]
max_turns: 20
timeout_seconds: 600
allowed_tools: [Read, Glob, Grep, Skill, Write, Edit, Bash]
---

Our Order API references types of the Customer API via «OpenAPISpecReference». The generated order-api.yml expects customer-api.yml in the same directory, but in our build the specs of other teams are in ../shared-specs/. We have about 20 such references. How do we tell JEAF Generator where the referenced specs are?
