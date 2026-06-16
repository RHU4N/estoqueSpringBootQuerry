package com.example.estoque.controllers;

import com.example.estoque.entities.Material;
import com.example.estoque.entities.TipoMovimentacao;
import com.example.estoque.repositories.MaterialRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/material")
public class MaterialController {

    private final MaterialRepository materialRepository;

    public MaterialController(MaterialRepository materialRepository) {
        this.materialRepository = materialRepository;
    }

    //3. Cadastrar novos materiais
    //O sistema deverá permitir o cadastro de novos materiais, contendo validações para os seguintes campos:
    //valor unitário;
    //quantidade;
    //categoria.
    @PostMapping
    public Material create(@RequestBody @Valid Material material) {
        return materialRepository.save(material);
    }

    //2. Listar todos os materiais cadastrados
    //O sistema deverá permitir a listagem completa de todos os materiais cadastrados no banco de dados.
    @GetMapping
    public List<Material> findAll() {
        return materialRepository.findAll();
    }

    @GetMapping("/{id}")
    public Material findById(@PathVariable Long id) {
        return materialRepository.findById(id).orElseThrow(() -> new RuntimeException("Material não encontrado"));
    }

    @PutMapping("/{id}")
    public Material update(@PathVariable Long id, @RequestBody @Valid Material nm) {
        Material material = materialRepository.findById(id).orElseThrow(() -> new RuntimeException("Material não encontrado"));
        material.setNome(nm.getNome());
        material.setDescricao(nm.getDescricao());
        material.setValor_unit(nm.getValor_unit());
        material.setQuantidade(nm.getQuantidade());
        material.setCategoria(nm.getCategoria());
        return materialRepository.save(material);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        materialRepository.deleteById(id);
    }

    //1. Listar o valor total por categoria do material
    //O sistema deverá listar o valor total por categoria do material, considerando:
    //quantidade registrada;
    //valor unitário;
    //categoria do material.
    @GetMapping("/porCat")
    public Map<String, Double> valorCat() {

        List<Material> materials = materialRepository.findAll();
        Map<String, Double> result = new HashMap<>();

        for (Material material : materials) {
            String cat = material.getCategoria().getNome_cat();

            BigDecimal valor = material.getValor_unit().multiply(BigDecimal.valueOf(material.getQuantidade()));
            result.put(cat, valor.doubleValue());

        }

        return result;
    }

    //8. Identificar materiais que atingiram limites de estoque
    //O sistema deverá identificar os materiais que tenham atingido os limites estabelecidos para o estoque:
    //limite mínimo: 0;
    //limite máximo: 100.
    //Também deverá ser apresentado o percentual de nível atingido no estoque.
    @GetMapping("/limite")
    public List<Map<String, Object>> limite() {
        List<Material> materials = materialRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();

        for (Material material : materials) {
            Map<String, Object> item = new HashMap<>();

            String nome = material.getNome() == null ? "" : material.getNome();
            int qtd = material.getQuantidade();
            item.put("nome", nome);
            item.put("quantidade", qtd);

            double perc = (qtd / 100.0)*100;
            item.put("percentual", perc+"%");

            if(material.getQuantidade() > 0 && material.getQuantidade() <= 20) {
                item.put("status", "MINIMO");
            }
            else if(material.getQuantidade() >= 100){
                item.put("status", "MAXIMO");
            }
            else{
                item.put("status", "NORMAL");
            }

            result.add(item);

        }

        return result;
    }


}
