package com.solano.livros.controller;

import com.solano.livros.Livro;
import com.solano.livros.repository.LivroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LivrosControllerTest {

    @Mock
    private LivroRepository repository;

    @InjectMocks
    private LivroController controller;

    private Livro livro;

    @BeforeEach
    void preparar() {
        livro = new Livro(
                1L,
                "teste",
                "teste",
                "12312131321",
                new BigDecimal("19.90"),
                LocalDate.of(2010, 10, 10)
        );
    }

    @Test
    void deveCadastrarLivro() {
        when(repository.save(any(Livro.class))).thenAnswer(invocacao -> {
            Livro salvo = invocacao.getArgument(0);
            salvo.setId(1L);
            return salvo;
        });

        var resposta = controller.cadastrar(livro);

        assertEquals(HttpStatus.CREATED, resposta.getStatusCode());
        assertEquals(URI.create("/livros/1"), resposta.getHeaders().getLocation());
        Livro cadastrado = resposta.getBody();
        assertNotNull(cadastrado);
        assertEquals(livro.getTitulo(), cadastrado.getTitulo());
    }

    @Test
    void deveListarLivros() {
        when(repository.findAll()).thenReturn(List.of(livro));

        assertEquals(List.of(livro), controller.listar());
        verify(repository, only()).findAll();
    }

    @Test
    void deveBuscarLivroPeloId() {
        when(repository.findById(1L)).thenReturn(Optional.of(livro));

        assertSame(livro, controller.buscarPorId(1L));
    }

    @Test
    void deveSinalizar404QuandoLivroNaoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        var erro = assertThrows(
                ResponseStatusException.class,
                () -> controller.buscarPorId(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, erro.getStatusCode());
    }

    @Test
    void deveAtualizarLivroMantendoId() {
        Livro dados = new Livro();
        dados.setTitulo("Título novo");

        when(repository.findById(1L)).thenReturn(Optional.of(livro));
        when(repository.save(livro)).thenReturn(livro);

        Livro atualizado = controller.atualizar(1L, dados);

        assertEquals(1L, atualizado.getId());
        assertEquals("Título novo", atualizado.getTitulo());
        verify(repository).save(livro);
    }

    @Test
    void deveExcluirLivroEncontrado() {
        when(repository.findById(1L)).thenReturn(Optional.of(livro));

        controller.excluir(1L);

        verify(repository).delete(livro);
    }
}
