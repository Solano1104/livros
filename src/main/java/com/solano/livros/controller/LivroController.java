package com.solano.livros.controller;
import com.solano.livros.Livro;
import com.solano.livros.repository.LivroRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import static java.math.BigDecimal.ZERO;

@RestController
@RequestMapping("/livros")
public class LivroController {

    private final LivroRepository repository;

    public LivroController(LivroRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<Livro> cadastrar(@RequestBody Livro dados) {
        Livro livro = new Livro();
        copiarDados(dados, livro);
        Livro salvo = repository.save(livro);

        return ResponseEntity
                .created(URI.create("/livros/" + salvo.getId()))
                .body(salvo);
    }

    @GetMapping
    public List<Livro> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Livro buscarPorId(@PathVariable("id") Long id) {
        return buscarLivro(id);
    }

    @PutMapping("/{id}")
    public Livro atualizar(@PathVariable("id") Long id, @RequestBody Livro dados) {
        Livro livro = buscarLivro(id);
        copiarDados(dados, livro);
        return repository.save(livro);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable("id") Long id) {
        repository.delete(buscarLivro(id));
    }

    private Livro buscarLivro(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Livro não encontrado"));
    }

    private void copiarDados(Livro origem, Livro destino) {
        destino.setTitulo(origem.getTitulo());
        destino.setAutor(origem.getAutor());
        destino.setCodigoIsbn(origem.getCodigoIsbn());
        destino.setPreco(origem.getPreco());
        destino.setAnoPublicacao(origem.getAnoPublicacao());
    }

    private void  validaLivro(Livro livro){
        if (livro == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Informe os dados do seu livro");
        }

        List<String> erros = new ArrayList<>();

        if(livro.getTitulo() == null || livro.getTitulo().isBlank()) {
            erros.add("O titulo precisa ser prechido");
        }

        if(livro.getAutor() == null || livro.getAutor().isBlank()) {
            erros.add("O autor precisa ser prechido");
        }

        if(livro.getCodigoIsbn() == null || !livro.getCodigoIsbn().matches("[0-9]{13}")) {
            erros.add("O ISBN precisa ter extamente 13 digitos ");
        }

        if(livro.getPreco() == null || !(livro.getPreco().compareTo(BigDecimal.valueOf(1)) <=0)) {
            erros.add("O preço precisa ser maior que 0 ");
        }

        if(livro.getAnoPublicacao() == null ) {
            erros.add("A data de publicação não foi preenchida ");
        }

        if(!erros.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, String.join(" ", erros));
        }


    }

}
