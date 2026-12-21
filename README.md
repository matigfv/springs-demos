# hexagonal

Hexagonal architecture (ports and adapters) in a Spring Boot app: build a team of 3 Pokemon with no repeated type.

| Package | What lives there |
|---|---|
| `dominio` | `Pokemon` and `Equipo`, with the rule "3 Pokemon, no repeated type". Plain Java. |
| `aplicacion` | The use case `ArmarEquipo` and the output port `CatalogoPokemon`. Plain Java. |
| `infraestructura` | The adapters: `EquipoController` (REST), `ConsolaRunner`, `CatalogoEnMemoria`, `CatalogoPokeApi`. |

Dependencies point inward: `infraestructura` -> `aplicacion` -> `dominio`.

Requires Java 25.

```
mvn spring-boot:run
mvn spring-boot:run "-Dspring-boot.run.profiles=pokeapi"
```

In IntelliJ: Run configuration, Active profiles, `pokeapi`. Try the endpoint with `request.http`.

| Profile | Effect |
|---|---|
| none | The catalog lives in memory. |
| `pokeapi` | The catalog calls https://pokeapi.co. |
| `consola` | Also prints a team on startup. Names go as arguments: `consola` then `gengar onix eevee`. |

`GET /equipo?nombres=pikachu,squirtle,charmander` answers the team, or 400 when a rule breaks.
