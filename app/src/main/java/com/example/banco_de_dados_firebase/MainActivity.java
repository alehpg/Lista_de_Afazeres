package com.example.banco_de_dados_firebase;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.banco_de_dados_firebase.databinding.ActivityMainBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private FirebaseAuth mAuth;
    private static final String TAG = "MainActivity";

    private EditText editTextEmail, editTextPassword;

    // Constantes da notificação
    private static final String CHANNEL_ID = "login_channel";
    private static final int NOTIFICATION_ID = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: Iniciou o app");
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        mAuth = FirebaseAuth.getInstance();

        // Criar canal de notificação
        criarCanalNotificacao();

        // Permissão Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
            }
        }

        // Botão Logar
        binding.botaoLogar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d(TAG, "onClick: clicou no botao logar");
                Logar(binding.editTextEmail.getText().toString(), binding.editTextPassword.getText().toString());
            }
        });

        // Botão Sair
        binding.botaoSair.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                botaoSair();
                Log.d(TAG, "onClick: clicou no botao botaoSair");
            }
        });
    }

    // Validação de Email e Senha
    public void Logar(String email, String Password) {
        if (email.isEmpty()) {
            binding.editTextEmail.setError("Por favor, insira seu email");
            return;
        }
        if (Password.isEmpty()) {
            binding.editTextPassword.setError("Por favor, insira sua senha");
            return;
        }

        // Autenticação Firebase
        mAuth.signInWithEmailAndPassword(email, Password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // Login OK
                            Log.d(TAG, "signInWithEmailAndPassword:success");
                            Toast.makeText(getApplicationContext(), "Logado com sucesso", Toast.LENGTH_SHORT).show();

                            FirebaseUser user = mAuth.getCurrentUser();
                            updateUI();

                            // Disparar notificação
                            if (user != null) {
                                mostrarNotificacao("Login realizado", "Bem-vindo, " + user.getEmail());
                            }

                            // Abre a próxima Activity
                            Intent intent = new Intent(MainActivity.this, segundaActivity.class);
                            startActivity(intent);
                        } else {
                            // Falha
                            Log.w(TAG, "signInWithEmailAndPassword:failure", task.getException());
                            Toast.makeText(getApplicationContext(), "Autenticação falhou.", Toast.LENGTH_SHORT).show();
                            updateUI();
                        }
                    }
                });
    }

    // Parte de Deslogar
    public void botaoSair() {
        Toast.makeText(getApplicationContext(), "Logout efetuado com sucesso", Toast.LENGTH_SHORT).show();
        FirebaseAuth.getInstance().signOut();
        updateUI();

        // Disparar notificação
        mostrarNotificacao("Logout efetuado", "Você saiu da sua conta.");
    }

    // Atualiza interface
    private void updateUI() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            binding.usuarioLogado.setText("Usuario: " + user.getEmail());
        } else {
            binding.usuarioLogado.setText("Nenhum usuario logado");
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        updateUI();

        // 🔔 Notificação automática ao abrir o app
        if (currentUser != null) {
            mostrarNotificacao("Sessão ativa", "Bem-vindo de volta, " + currentUser.getEmail());
        } else {
            mostrarNotificacao("Nenhum usuário logado", "Por favor, faça login para continuar.");
        }
    }

    // Criar canal de notificação
    private void criarCanalNotificacao() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Canal Login";
            String description = "Canal para notificações de login/logout";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);
            channel.enableLights(true);
            channel.setLightColor(Color.BLUE);
            channel.enableVibration(true);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    // Mostrar a notificação
    private void mostrarNotificacao(String titulo, String mensagem) {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.img_1)
                .setContentTitle(titulo)
                .setContentText(mensagem)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
                            == PackageManager.PERMISSION_GRANTED) {
                notificationManager.notify(NOTIFICATION_ID, builder.build());
            }
        }
    }
}
