package com.contaspagar.domain.model;

import com.contaspagar.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class FornecedorTest {

    @Test
    void deveCriarFornecedorValido() {
        Fornecedor f = new Fornecedor("Papelaria Central");
        assertThat(f.getId()).isNotNull();
        assertThat(f.getNome()).isEqualTo("Papelaria Central");
    }

    @Test
    void deveRejeitarNomeVazio() {
        assertThatThrownBy(() -> new Fornecedor(""))
            .isInstanceOf(DomainException.class);
    }

    @Test
    void deveRejeitarNomeSomenteEspacos() {
        assertThatThrownBy(() -> new Fornecedor("   "))
            .isInstanceOf(DomainException.class);
    }

    @Test
    void deveRejeitarNomeNulo() {
        assertThatThrownBy(() -> new Fornecedor(null))
            .isInstanceOf(NullPointerException.class);
    }

    @Test
    void deveReconstituirComIdExistente() {
        Fornecedor original = new Fornecedor("Distribuidora Y");
        Fornecedor reconstituido = Fornecedor.reconstituir(original.getId(), original.getNome());
        assertThat(reconstituido.getId()).isEqualTo(original.getId());
        assertThat(reconstituido.getNome()).isEqualTo(original.getNome());
    }
}
