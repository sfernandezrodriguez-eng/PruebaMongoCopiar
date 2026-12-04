package org.example.service;

import org.example.model.Pokemon;
import org.example.repository.PokemonRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PokemonService {

    private final PokemonRepository pokemonRepository;

    public PokemonService(PokemonRepository pokemonRepository) {
        this.pokemonRepository = pokemonRepository;
    }

    public Pokemon upsert(Pokemon pokemon) {
        return pokemonRepository.save(pokemon);
    }

    public Pokemon upsertWithAdestrador(Pokemon pokemon, String idAdestrador) {
        pokemon.setIdAdestrador(idAdestrador);
        return pokemonRepository.save(pokemon);
    }

    public List<Pokemon> listPokemons() {
        return pokemonRepository.findAll();
    }

    public Optional<Pokemon> getPokemonById(String id) {
        return pokemonRepository.findById(id);
    }

    public void deletePokemon(String id) {
        pokemonRepository.deleteById(id);
    }
}
