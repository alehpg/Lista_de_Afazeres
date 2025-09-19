package com.example.banco_de_dados_firebase;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.app.Activity;
import android.widget.Button;
import android.widget.EditText;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class segundaActivity extends Activity {

    // Campo de texto onde o usuário digita a tarefa
    private EditText inputTarefa;
    // Adapter que conecta a lista de tarefas ao RecyclerView
    private TarefaAdapter adapter;
    // Lista que armazena as tarefas
    private ArrayList<Tarefa> listaTarefas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Define qual layout XML esta Activity vai usar
        setContentView(R.layout.segunda_activity);

        // Pegando as referências dos elementos da tela pelo ID
        inputTarefa = findViewById(R.id.inputTarefa);
        Button botaoAdicionar = findViewById(R.id.botaoAdicionar);
        RecyclerView recyclerTarefas = findViewById(R.id.recyclerTarefas);

        // Inicializa a lista de tarefas (vazia no começo)
        listaTarefas = new ArrayList<>();

        // Cria o adapter ligando a lista ao RecyclerView
        adapter = new TarefaAdapter(this, listaTarefas);

        // Define que o RecyclerView será exibido em formato de lista vertical
        recyclerTarefas.setLayoutManager(new LinearLayoutManager(this));

        // Conecta o RecyclerView ao adapter
        recyclerTarefas.setAdapter(adapter);

        // Configura o clique no botão "Adicionar"
        botaoAdicionar.setOnClickListener(v -> {
            // Pega o texto digitado no campo
            String textoTarefa = inputTarefa.getText().toString();

            // Só adiciona se não estiver vazio
            if (!textoTarefa.isEmpty()) {
                // Cria um objeto Tarefa
                Tarefa novaTarefa = new Tarefa(textoTarefa);

                // Adiciona na lista
                listaTarefas.add(novaTarefa);

                // Notifica o adapter que a lista mudou (para atualizar a tela)
                adapter.notifyItemInserted(listaTarefas.size() - 1);

                // Limpa o campo de texto
                inputTarefa.setText("");
            }
        });

        // 🔔 Agendar notificação a cada 3 horas
        agendarNotificacao();
    }

    /**
     * Função que agenda um lembrete de notificação a cada 3 horas
     */
    private void agendarNotificacao() {
        // Pega o serviço de alarmes do Android
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        // Cria uma Intent que será enviada para o BroadcastReceiver (LembreteReceiver)
        Intent intent = new Intent(this, LembreteReceiver.class);

        // Cria um PendingIntent que vai "guardar" essa Intent até o momento certo
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Define intervalo de 3 horas em milissegundos
        long intervalo = 60 * 1000; // 1 minuto
        // Dispara 5 segundos depois do app abrir (para teste imediato)
        long triggerAt = System.currentTimeMillis() + 5000; // 5 segundos

        // Configura o alarme para repetir de 3 em 3 horas
        if (alarmManager != null) {
            alarmManager.setInexactRepeating(
                    AlarmManager.RTC_WAKEUP, // Acorda o dispositivo se estiver em descanso
                    triggerAt,               // Primeira execução
                    intervalo,               // Intervalo entre execuções
                    pendingIntent            // O que será executado
            );
        }
    }
}
