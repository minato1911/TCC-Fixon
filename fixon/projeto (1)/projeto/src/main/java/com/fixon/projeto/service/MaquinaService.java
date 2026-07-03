package com.fixon.projeto.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fixon.projeto.Enums.StatusMaquina;
import com.fixon.projeto.dto.MaquinaRequest;
import com.fixon.projeto.model.Maquina;
import com.fixon.projeto.model.Setor;
import com.fixon.projeto.repository.MaquinaRepository;
import com.fixon.projeto.repository.SetorRepository;

@Service
public class MaquinaService {

    private final MaquinaRepository maquinas;
    private final SetorRepository setores;

    public MaquinaService(MaquinaRepository maquinas, SetorRepository setores) {
        this.maquinas = maquinas;
        this.setores = setores;
    }

    public List<Maquina> listar() {
        return maquinas.findAll();
    }

    @Transactional
    public Maquina salvar(MaquinaRequest request) {
        Maquina maquina = request.codigo() == null
                ? new Maquina()
                : maquinas.findByCodigo(request.codigo()).orElseGet(Maquina::new);

        Setor setor = request.setorId() == null
                ? null
                : setores.findById(request.setorId()).orElseThrow(() -> new IllegalArgumentException("Setor nao encontrado."));

        maquina.setCodigo(request.codigo());
        maquina.setNome(request.nome());
        maquina.setSetor(setor);
        maquina.setStatus(request.status() == null ? StatusMaquina.ATIVA : request.status());
        return maquinas.save(maquina);
    }

    @Transactional
    public void remover(Long id) {
        maquinas.deleteById(id);
    }
}
