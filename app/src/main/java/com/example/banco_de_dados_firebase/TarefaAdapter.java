package com.example.banco_de_dados_firebase;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class TarefaAdapter extends RecyclerView.Adapter<TarefaAdapter.TarefaViewHolder> {

    /*VARIAVEIS ULTILIZADAS*/
    private final ArrayList<Tarefa> tarefas;
    private final Context context;

    public TarefaAdapter(Context context, ArrayList<Tarefa> listaTarefas) {
        this.context = context;// pega o contexto
        this.tarefas = listaTarefas;// pega a lista de tarefas
    }

    @NonNull
    @Override
    public TarefaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_tarefa, parent, false);
        return new TarefaViewHolder(view);// infla o layout do item tarefa
    }


    @Override
    public void onBindViewHolder(@NonNull TarefaViewHolder holder, int position) {
        Tarefa tarefa = tarefas.get(position);// pega a tarefa na posição
        holder.textTarefa.setText(tarefa.getTexto());// define o texto da tarefa
        holder.checkTarefa.setChecked(tarefa.isConcluida());// define o status da tarefa

         // Atualiza o status da tarefa quando o checkbox é clicado

        holder.checkTarefa.setOnCheckedChangeListener((buttonView, isChecked) -> {
            tarefa.setConcluida(isChecked);
        });// atualiza o status da tarefa

         // Remove a tarefa quando o botão de deletar é clicado
        holder.botaoDeletar.setOnClickListener(v -> {
            tarefas.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, tarefas.size());
        });// remove a tarefa da lista
    }

    @Override
    public int getItemCount() {
        return tarefas.size();// retorna o tamanho da lista de tarefas
    }

    public static class TarefaViewHolder extends RecyclerView.ViewHolder {
        CheckBox checkTarefa;// checkbox para marcar a tarefa como concluida
        TextView textTarefa;// texto da tarefa
        ImageButton botaoDeletar;// botao para deletar a tarefa

        public TarefaViewHolder(@NonNull View itemView) {
            super(itemView);// construtor da classe
             // inicializa as variaveis
            checkTarefa = itemView.findViewById(R.id.checkTarefa);
            textTarefa = itemView.findViewById(R.id.textTarefa);
            botaoDeletar = itemView.findViewById(R.id.botaoDeletar);
        }
    }
}
