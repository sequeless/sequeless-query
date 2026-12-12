# Changelog

* The following workspace dependencies were updated
    * org.sequeless:query-field bumped to 0.1.1

* The following workspace dependencies were updated
    * org.sequeless:query-field bumped to 0.2.1

## [0.6.0](https://github.com/sequeless/sequeless-query/compare/query-schema-adapter-v0.5.1...query-schema-adapter-v0.6.0) (2026-12-12)


### Features

* **query:** add a state field over the state column ([8ee3645](https://github.com/sequeless/sequeless-query/commit/8ee36455f0f8ebfea5ee3b7ca5656f898ca9927f))
* **query:** filterable honours the ontology filterable hint ([#31](https://github.com/sequeless/sequeless-query/issues/31)) ([6a1dd33](https://github.com/sequeless/sequeless-query/commit/6a1dd33e8b653714e825ac7ac13124f31399c9d7))
* **query:** sort honours the ontology sortable hint ([#29](https://github.com/sequeless/sequeless-query/issues/29)) ([3a1437d](https://github.com/sequeless/sequeless-query/commit/3a1437de16fac14c43e2fd07ba55190f580d7c07))
* **schema:** no consistent ontology is UNKNOWN_TENANT (spec 14 Q19) ([#9](https://github.com/sequeless/sequeless-query/issues/9)) ([7105a22](https://github.com/sequeless/sequeless-query/commit/7105a228d868e6e14466e0261de45ae2401f48e1))
* **schema:** query-schema-adapter maps the Schema to Fields ([#7](https://github.com/sequeless/sequeless-query/issues/7)) ([35e6d3d](https://github.com/sequeless/sequeless-query/commit/35e6d3d2782297327cac2b79fc8a06ceab558a28))


### Bug Fixes

* **query:** a root's scope includes its subtypes' properties (spec 17, sequeless-prototype [#45](https://github.com/sequeless/sequeless-query/issues/45)) ([#24](https://github.com/sequeless/sequeless-query/issues/24)) ([c231973](https://github.com/sequeless/sequeless-query/commit/c2319738550c022337bca022233a8636eea40179))
* **query:** a single-valued property is sortable (spec 17, sequeless-prototype [#45](https://github.com/sequeless/sequeless-query/issues/45)) ([#21](https://github.com/sequeless/sequeless-query/issues/21)) ([83e7dc4](https://github.com/sequeless/sequeless-query/commit/83e7dc4c605e1bbda85ea662695a029934191f2f))
* **query:** javadoc of the six modules that release at 0.1.1 (spec 14 item 5) ([#18](https://github.com/sequeless/sequeless-query/issues/18)) ([bb82d43](https://github.com/sequeless/sequeless-query/commit/bb82d4382786894ae4a71295bb65db3f7f8337ec))
* **query:** the five modules deploy to this repository's packages (spec 14 item 5) ([#19](https://github.com/sequeless/sequeless-query/issues/19)) ([316f4e1](https://github.com/sequeless/sequeless-query/commit/316f4e18ece5c07cbae6d4165fca1c942a1d44cb))


### Documentation

* fix stale and inconsistent contributor docs ([77fe1ae](https://github.com/sequeless/sequeless-query/commit/77fe1aececd4be9d6d5fe749fb8318a0df70451d))
* parity test comment states the sort and filter rules ([#33](https://github.com/sequeless/sequeless-query/issues/33)) ([854777e](https://github.com/sequeless/sequeless-query/commit/854777eba37bb06d5dcf303bf557b7700c22e013))
* remove external spec and decision references from code ([a2aeea8](https://github.com/sequeless/sequeless-query/commit/a2aeea82be0304d739814ee1ab14ea766822a214))
* remove Navigator references ([361c08c](https://github.com/sequeless/sequeless-query/commit/361c08cf1f5f841dd9cdf7ecee5981bef2b25ac2))
* remove references to deleted ADRs and specs ([ab7bdda](https://github.com/sequeless/sequeless-query/commit/ab7bddabf6aaf943ac8026e27d47a75e27e35bc7))
* remove spec 17 references ([d84d03d](https://github.com/sequeless/sequeless-query/commit/d84d03da8fdbd7472bfd445cf3aedeb29ebe64e7))
* remove stale field-contract.md citations from code ([79d11ae](https://github.com/sequeless/sequeless-query/commit/79d11aeb7cd3856b03f772ce6dbbefce7c478dca))

## [0.5.0](https://github.com/sequeless/sequeless-query/compare/query-schema-adapter-v0.4.0...query-schema-adapter-v0.5.0) (2026-12-07)


### Features

* **query:** add a state field over the state column ([8ee3645](https://github.com/sequeless/sequeless-query/commit/8ee36455f0f8ebfea5ee3b7ca5656f898ca9927f))


### Dependencies

* The following workspace dependencies were updated
    * org.sequeless:query-field bumped to 0.2.0

## [0.4.0](https://github.com/sequeless/sequeless-query/compare/query-schema-adapter-v0.3.0...query-schema-adapter-v0.4.0) (2026-11-28)


### Features

* **query:** filterable honours the ontology filterable hint ([#31](https://github.com/sequeless/sequeless-query/issues/31)) ([6a1dd33](https://github.com/sequeless/sequeless-query/commit/6a1dd33e8b653714e825ac7ac13124f31399c9d7))


### Documentation

* parity test comment states the sort and filter rules ([#33](https://github.com/sequeless/sequeless-query/issues/33)) ([854777e](https://github.com/sequeless/sequeless-query/commit/854777eba37bb06d5dcf303bf557b7700c22e013))

## [0.3.0](https://github.com/sequeless/sequeless-query/compare/query-schema-adapter-v0.2.4...query-schema-adapter-v0.3.0) (2026-11-28)


### Features

* **query:** sort honours the ontology sortable hint ([#29](https://github.com/sequeless/sequeless-query/issues/29)) ([3a1437d](https://github.com/sequeless/sequeless-query/commit/3a1437de16fac14c43e2fd07ba55190f580d7c07))

## [0.2.4](https://github.com/sequeless/sequeless-query/compare/query-schema-adapter-v0.2.3...query-schema-adapter-v0.2.4) (2026-11-28)


### Documentation

* fix stale and inconsistent contributor docs ([77fe1ae](https://github.com/sequeless/sequeless-query/commit/77fe1aececd4be9d6d5fe749fb8318a0df70451d))
* remove external spec and decision references from code ([a2aeea8](https://github.com/sequeless/sequeless-query/commit/a2aeea82be0304d739814ee1ab14ea766822a214))
* remove Navigator references ([361c08c](https://github.com/sequeless/sequeless-query/commit/361c08cf1f5f841dd9cdf7ecee5981bef2b25ac2))
* remove references to deleted ADRs and specs ([ab7bdda](https://github.com/sequeless/sequeless-query/commit/ab7bddabf6aaf943ac8026e27d47a75e27e35bc7))
* remove spec 17 references ([d84d03d](https://github.com/sequeless/sequeless-query/commit/d84d03da8fdbd7472bfd445cf3aedeb29ebe64e7))
* remove stale field-contract.md citations from code ([79d11ae](https://github.com/sequeless/sequeless-query/commit/79d11aeb7cd3856b03f772ce6dbbefce7c478dca))


### Dependencies

* The following workspace dependencies were updated
    * org.sequeless:query-field bumped to 0.1.2

## [0.2.3](https://github.com/sequeless/sequeless-query/compare/query-schema-adapter-v0.2.2...query-schema-adapter-v0.2.3) (2026-11-26)


### Bug Fixes

* **query:** a root's scope includes its subtypes' properties (spec 17, sequeless-prototype [#45](https://github.com/sequeless/sequeless-query/issues/45)) ([#24](https://github.com/sequeless/sequeless-query/issues/24)) ([c231973](https://github.com/sequeless/sequeless-query/commit/c2319738550c022337bca022233a8636eea40179))

## [0.2.2](https://github.com/sequeless/sequeless-query/compare/query-schema-adapter-v0.2.1...query-schema-adapter-v0.2.2) (2026-11-26)


### Bug Fixes

* **query:** a single-valued property is sortable (spec 17, sequeless-prototype [#45](https://github.com/sequeless/sequeless-query/issues/45)) ([#21](https://github.com/sequeless/sequeless-query/issues/21)) ([83e7dc4](https://github.com/sequeless/sequeless-query/commit/83e7dc4c605e1bbda85ea662695a029934191f2f))

## [0.2.1](https://github.com/sequeless/sequeless-query/compare/query-schema-adapter-v0.2.0...query-schema-adapter-v0.2.1) (2026-11-26)


### Bug Fixes

* **query:** the five modules deploy to this repository's packages (spec 14 item 5) ([#19](https://github.com/sequeless/sequeless-query/issues/19)) ([316f4e1](https://github.com/sequeless/sequeless-query/commit/316f4e18ece5c07cbae6d4165fca1c942a1d44cb))

## [0.2.0](https://github.com/sequeless/sequeless-query/compare/query-schema-adapter-v0.1.1...query-schema-adapter-v0.2.0) (2026-11-26)


### Features

* **schema:** no consistent ontology is UNKNOWN_TENANT (spec 14 Q19) ([#9](https://github.com/sequeless/sequeless-query/issues/9)) ([7105a22](https://github.com/sequeless/sequeless-query/commit/7105a228d868e6e14466e0261de45ae2401f48e1))
* **schema:** query-schema-adapter maps the Schema to Fields ([#7](https://github.com/sequeless/sequeless-query/issues/7)) ([35e6d3d](https://github.com/sequeless/sequeless-query/commit/35e6d3d2782297327cac2b79fc8a06ceab558a28))


### Bug Fixes

* **query:** javadoc of the six modules that release at 0.1.1 (spec 14 item 5) ([#18](https://github.com/sequeless/sequeless-query/issues/18)) ([bb82d43](https://github.com/sequeless/sequeless-query/commit/bb82d4382786894ae4a71295bb65db3f7f8337ec))

## 0.1.0 (2026-11-26)


### Features

* **schema:** no consistent ontology is UNKNOWN_TENANT (spec 14 Q19) ([#9](https://github.com/sequeless/sequeless-query/issues/9)) ([7105a22](https://github.com/sequeless/sequeless-query/commit/7105a228d868e6e14466e0261de45ae2401f48e1))
* **schema:** query-schema-adapter maps the Schema to Fields ([#7](https://github.com/sequeless/sequeless-query/issues/7)) ([35e6d3d](https://github.com/sequeless/sequeless-query/commit/35e6d3d2782297327cac2b79fc8a06ceab558a28))


### Dependencies

* The following workspace dependencies were updated
    * org.sequeless:query-field bumped to 0.1.0
