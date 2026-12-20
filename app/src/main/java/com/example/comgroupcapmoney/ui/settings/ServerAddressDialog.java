package com.example.comgroupcapmoney.ui.settings;

import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.example.comgroupcapmoney.R;
import com.example.comgroupcapmoney.data.api.ServerAddress;
import com.example.comgroupcapmoney.data.api.ServerConfig;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputLayout;

// Nhap dia chi may chu backend (IP may tinh trong mang LAN) de chay app tren dien thoai that.
// Luu xong bao ket qua qua FragmentResult RESULT_KEY de man goi cap nhat nhan.
public class ServerAddressDialog extends BottomSheetDialogFragment {

    public static final String TAG = "server_address";
    public static final String RESULT_KEY = "server_address_changed";

    private TextInputLayout layoutAddress;
    private EditText etAddress;
    private MaterialButton btnSave;
    private View progress;
    private boolean checking;

    public static ServerAddressDialog newInstance() {
        return new ServerAddressDialog();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_server_address, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        layoutAddress = view.findViewById(R.id.server_layout_address);
        etAddress = view.findViewById(R.id.server_et_address);
        btnSave = view.findViewById(R.id.server_btn_save);
        progress = view.findViewById(R.id.server_progress);

        if (savedInstanceState == null) {
            etAddress.setText(ServerAddress.display(ServerConfig.getOrigin()));
            etAddress.setSelection(etAddress.length());
        }
        etAddress.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                layoutAddress.setError(null);
            }
        });
        etAddress.setOnEditorActionListener((v, actionId, event) -> {
            submit();
            return true;
        });

        view.findViewById(R.id.server_btn_cancel).setOnClickListener(v -> dismiss());
        view.findViewById(R.id.server_btn_default).setOnClickListener(v ->
                etAddress.setText(ServerAddress.display(ServerConfig.DEFAULT_ORIGIN)));
        btnSave.setOnClickListener(v -> submit());
    }

    private void submit() {
        if (checking) return;
        String typed = etAddress.getText() != null ? etAddress.getText().toString() : "";
        String origin = ServerAddress.normalize(typed);
        if (origin == null) {
            layoutAddress.setError(getString(R.string.server_err_invalid));
            return;
        }

        // Luu ngay ca khi chua ket noi duoc: co the nguoi dung dat dia chi truoc roi moi bat backend
        Context appContext = requireContext().getApplicationContext();
        ServerConfig.save(appContext, origin);
        setChecking(true);
        ServerConfig.checkReachable(origin, reachable -> {
            String shown = ServerAddress.display(origin);
            Toast.makeText(appContext,
                    reachable ? appContext.getString(R.string.server_saved_ok, shown)
                            : appContext.getString(R.string.server_saved_unreachable, shown),
                    reachable ? Toast.LENGTH_SHORT : Toast.LENGTH_LONG).show();
            if (!isAdded()) return;
            setChecking(false);
            getParentFragmentManager().setFragmentResult(RESULT_KEY, new Bundle());
            dismiss();
        });
    }

    private void setChecking(boolean value) {
        checking = value;
        btnSave.setText(value ? "" : getString(R.string.common_save));
        btnSave.setEnabled(!value);
        progress.setVisibility(value ? View.VISIBLE : View.GONE);
        etAddress.setEnabled(!value);
    }
}
