# rimfrost-template-micro-fe-bff changelog

Changelog of rimfrost-template-micro-fe-bff.

## 0.2.0 (2026-12-16)

### Features

-  implementera genererat BFF-API och ilogga informationsaccess (FKPOC-1595) ([8eece](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/8eece408fd9bdb5) LisaWedin_Ductus)  

### Bug Fixes

-  åtgärda review-kommentarer (FKPOC-1595) ([f73d0](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/f73d0ac356f9666) LisaWedin_Ductus)  

### Dependency updates

- update forsakringskassan/.github digest to 1c8b290 ([37584](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/37584282ad1209f) renovate[bot])  
### Other changes


## rimfrost-1_3 (2026-11-16)

## 0.1.3 (2026-11-16)

### Bug Fixes

-  Add kafka configuration for ilogg-event channel ([ec2b2](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/ec2b23fe157465e) Lars Persson)  
-  **deps**  update dependency se.fk.rimfrost.framework.bff:rimfrost-framework-bff to v0.0.4 ([5a868](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/5a868a1ad9e8579) renovate[bot])  

### Dependency updates

- update forsakringskassan/.github digest to cbc0db8 ([a35ce](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/a35ce0a6f8a950f) renovate[bot])  
## 0.1.2 (2026-11-04)

### Bug Fixes

-  replace secrets with permissions in CI/release workflows ([dfa2d](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/dfa2d342c023b41) Ulf Slunga)  

## 0.1.1 (2026-11-04)

### Bug Fixes

-  **deps**  update dependency se.fk.rimfrost.framework.bff:rimfrost-framework-bff to v0.0.3 ([ea7a6](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/ea7a68a87ddd552) Ulf Slunga)  
-  **deps**  update dependency se.fk.rimfrost.framework.bff:rimfrost-framework-bff to v0.0.2 ([dded7](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/dded7ce5124cabd) renovate[bot])  

### Dependency updates

- pin forsakringskassan/.github action to cbd74f1 ([df9b1](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/df9b1bf0fe5509f) renovate[bot])  
## rimfrost-1_2 (2026-09-23)

## 0.1.0 (2026-09-23)

### Features

-  apply rimfrost-framework-bff (FKPOC-1075) ([ba0ce](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/ba0ce4b34bfd82a) LisaWedin_Ductus)  

### Bug Fixes

-  pin rimfrost-framework-bff to published 0.0.1 release ([47fd7](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/47fd7ebed5299fd) LisaWedin_Ductus)  

## 0.0.3 (2026-09-16)

### Bug Fixes

-  add CORS_ALLOW_CREDENTIALS support for cookie-based cross-origin auth ([5e13a](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/5e13aff074e7beb) LisaWedin_Ductus)  

### Other changes

**Add opt-in CORS_ALLOW_CREDENTIALS for cookie-based cross-origin auth**

* Consuming teams may run their own cookie/session auth, which requires 
* the BFF to respond with Access-Control-Allow-Credentials for 
* credentialed cross-origin requests to work. Defaults to false so local 
* dev and existing deployments are unaffected. 

[ca856](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/ca8563982fa1225) LisaWedin_Ductus *2026-09-16 10:55:57*


## 0.0.2 (2026-09-15)

### Bug Fixes

-  CORS was never actually enabled, only the ignored typo property was set ([97071](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/97071bd6631d777) LisaWedin_Ductus)  

### Other changes


## 0.0.1 (2026-09-01)

### Breaking changes

-  release 1.0 ([9cbcb](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/9cbcb51711021f8) julolsso)  

### Features

-  adds krav docs ([2d399](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/2d39918df4af576) LisaWedin_Ductus)  
-  converts application to quarkus ([ad50a](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/ad50ac967d9f9cb) LisaWedin_Ductus)  
-  release 1.0 ([9cbcb](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/9cbcb51711021f8) julolsso)  
-  updates based on BE changes ([21add](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/21addb462b60236) LisaWedin_Ductus)  
-  spruce up for release ([99028](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/990287480fa8963) LisaWedin_Ductus)  
-  updates bff for demo ([2c798](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/2c79865c2042127) LisaWedin_Ductus)  
-  adds readme ([1752d](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/1752d4c5db72347) LisaWedin_Ductus)  

### Bug Fixes

-  removes redundant entry ([535a9](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/535a9345d812a4a) LisaWedin_Ductus)  
-  cleanup before pr ([6f642](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/6f6426590636db1) LisaWedin_Ductus)  

### Dependency updates

- add renovate.json ([322ba](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/322ba2fdacfb8a1) renovate[bot])  
### Other changes

**Merge branch 'main' of https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff**


[45d4d](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/45d4da651138249) julolsso *2026-05-06 11:25:39*

**Update README.md**


[c5a42](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/c5a422ed9cfbc28) julolsso *2026-03-05 14:34:10*

**update bff template**


[a0249](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/a0249464b4485ce) Julia Olsson *2026-02-10 13:23:11*

**lagt till en enkel pingfubnktion för att verifiera att kedjan fungerar**


[e2bd7](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/e2bd7ae0257f0ef) Julia Olsson *2026-02-10 10:19:13*

**ändringar efter kodgranskningen**


[9cf68](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/9cf680f15074ded) Julia Olsson Ductus *2026-02-06 07:47:50*

**template för en BFF**


[fc4ec](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/fc4ec207263e2f3) Julia Olsson Ductus *2026-02-05 14:02:09*

**Initial commit**


[13258](https://github.com/Forsakringskassan/rimfrost-template-micro-fe-bff/commit/13258dda2845f57) Julia Olsson Ductus *2026-02-05 10:17:53*


