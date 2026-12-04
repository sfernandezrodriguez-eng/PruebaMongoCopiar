package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import org.example.dto.PokemonAdestradorRequest;
import org.example.model.Adestrador;
import org.example.model.Pokemon;
import org.example.service.AdestradorService;
import org.example.service.PokemonService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping(RestExample.MAPPING)
public class RestExample {

    public static final String MAPPING = "";

    private final PokemonService pokemonService;
    private final AdestradorService adestradorService;

    public RestExample(PokemonService pokemonService, AdestradorService adestradorService) {
        this.pokemonService = pokemonService;
        this.adestradorService = adestradorService;
    }

    @Operation(summary = "Crear un Pokemon")
    @PostMapping("/pokemons")
    public Pokemon crearPokemon(@RequestBody Pokemon pokemon) {
        return pokemonService.upsert(pokemon);
    }

    @Operation(summary = "Crear un Pokemon e un Adestrador asociados")
    @PostMapping("/pokemons/com-adestrador")
    public ResponseEntity<Pokemon> crearPokemonConAdestrador(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos do Pokemon e do Adestrador que se gardarán en documentos separados",
                    content = @Content(examples = @ExampleObject(value = """
                            {
                              "pokemon": {
                                "nome": "Pikachu",
                                "tipo": ["Eléctrico"],
                                "nivel": 25,
                                "habilidades": ["Impactrueno", "Ataque rápido"]
                              },
                              "adestrador": {
                                "nome": "Ash",
                                "idade": 10,
                                "cidade": "Pueblo Paleta"
                              }
                            }
                            """))
            )
            @RequestBody PokemonAdestradorRequest request) {
        if (request == null || request.getPokemon() == null || request.getAdestrador() == null) {
            return ResponseEntity.badRequest().build();
        }

        request.getAdestrador().setId(null);
        request.getPokemon().setId(null);
        Adestrador adestrador = adestradorService.upsert(request.getAdestrador());
        Pokemon pokemon = pokemonService.upsertWithAdestrador(request.getPokemon(), adestrador.getId());
        return ResponseEntity.created(URI.create("/pokemons/" + pokemon.getId())).body(pokemon);
    }

    @Operation(summary = "Obter todos os Pokemon")
    @GetMapping("/pokemons")
    public List<Pokemon> obterPokemons() {
        return pokemonService.listPokemons();
    }

    @Operation(summary = "Obter Pokemon por ID")
    @GetMapping("/pokemons/{id}")
    public ResponseEntity<Pokemon> obterPokemonPorId(@PathVariable String id) {
        return pokemonService.getPokemonById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Obter o Adestrador dun Pokemon")
    @GetMapping("/pokemons/{id}/adestrador")
    public ResponseEntity<Adestrador> obterAdestradorDoPokemon(@PathVariable String id) {
        return pokemonService.getPokemonById(id)
                .filter(pokemon -> pokemon.getIdAdestrador() != null
                        && !pokemon.getIdAdestrador().isBlank())
                .flatMap(pokemon -> adestradorService.getAdestradorById(pokemon.getIdAdestrador()))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar un Pokemon")
    @PutMapping("/pokemons/{id}")
    public ResponseEntity<Pokemon> actualizarPokemon(@PathVariable String id, @RequestBody Pokemon datos) {
        return pokemonService.getPokemonById(id)
                .map(pokemon -> {
                    pokemon.setNome(datos.getNome());
                    pokemon.setTipo(datos.getTipo());
                    pokemon.setNivel(datos.getNivel());
                    pokemon.setHabilidades(datos.getHabilidades());
                    return ResponseEntity.ok(pokemonService.upsert(pokemon));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar un Pokemon")
    @DeleteMapping("/pokemons/{id}")
    public ResponseEntity<Void> eliminarPokemon(@PathVariable String id) {
        if (pokemonService.getPokemonById(id).isPresent()) {
            pokemonService.deletePokemon(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @Operation(summary = "Crear un Adestrador")
    @PostMapping("/adestradores")
    public Adestrador crearAdestrador(@RequestBody Adestrador adestrador) {
        return adestradorService.upsert(adestrador);
    }

    @Operation(summary = "Obter todos os Adestradores")
    @GetMapping("/adestradores")
    public List<Adestrador> obterAdestradores() {
        return adestradorService.listAdestradores();
    }

    @Operation(summary = "Obter Adestrador por ID")
    @GetMapping("/adestradores/{id}")
    public ResponseEntity<Adestrador> obterAdestradorPorId(@PathVariable String id) {
        return adestradorService.getAdestradorById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Actualizar un Adestrador")
    @PutMapping("/adestradores/{id}")
    public ResponseEntity<Adestrador> actualizarAdestrador(@PathVariable String id,
                                                           @RequestBody Adestrador datos) {
        return adestradorService.getAdestradorById(id)
                .map(adestrador -> {
                    adestrador.setNome(datos.getNome());
                    adestrador.setIdade(datos.getIdade());
                    adestrador.setCidade(datos.getCidade());
                    return ResponseEntity.ok(adestradorService.upsert(adestrador));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Eliminar un Adestrador")
    @DeleteMapping("/adestradores/{id}")
    public ResponseEntity<Void> eliminarAdestrador(@PathVariable String id) {
        if (adestradorService.getAdestradorById(id).isPresent()) {
            adestradorService.deleteAdestrador(id);
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
