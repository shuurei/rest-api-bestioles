package io.github.shuurei.bestioles.service;

import io.github.shuurei.bestioles.model.Species;

public record SpeciesDto(Integer id, String commonName, String latinName) {
    public static SpeciesDto of(Species species) {
        return new SpeciesDto(species.getId(), species.getCommonName(), species.getLatinName());
    }
}
