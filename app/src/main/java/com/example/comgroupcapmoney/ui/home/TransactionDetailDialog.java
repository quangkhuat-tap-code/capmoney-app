package com.example.comgroupcapmoney.ui.home;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.example.comgroupcapmoney.R;
import com.example.comgroupcapmoney.model.Transaction;
import com.example.comgroupcapmoney.ui.capture.CaptureExpenseActivity;
import com.example.comgroupcapmoney.utils.CurrencyUtils;
import com.example.comgroupcapmoney.utils.DateUtils;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.CircularProgressIndicator;

public class TransactionDetailDialog extends BottomSheetDialogFragment {

    private static final String ARG_TX = "tx";

    public static TransactionDetailDialog newInstance(Transaction tx) {
        TransactionDetailDialog dialog = new TransactionDetailDialog();
        Bundle args = new Bundle();
        args.putSerializable(ARG_TX, tx);
        dialog.setArguments(args);
        return dialog;
    }

    private Transaction tx;
    private HomeViewModel viewModel;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            tx = (Transaction) getArguments().getSerializable(ARG_TX);
        }
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        BottomSheetDialog dialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);
        dialog.setOnShowListener(d -> {
            FrameLayout bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                BottomSheetBehavior.from(bottomSheet).setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_transaction_detail, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (tx == null) {
            dismiss();
            return;
        }

        viewModel = new ViewModelProvider(requireActivity()).get(HomeViewModel.class);

        View btnCloseDetail = view.findViewById(R.id.btn_close_detail);
        if (btnCloseDetail != null) {
            btnCloseDetail.setOnClickListener(v -> dismiss());
        }

        View btnDetailAdd = view.findViewById(R.id.btn_detail_add);
        if (btnDetailAdd != null) {
            btnDetailAdd.setOnClickListener(v -> {
                dismiss();
                Intent intent = new Intent(requireContext(), CaptureExpenseActivity.class);
                if (tx != null && tx.getDayKey() != null) {
                    intent.putExtra(CaptureExpenseActivity.EXTRA_PRESELECTED_DATE, tx.getDayKey());
                }
                startActivity(intent);
            });
        }

        View layoutPhotoContainer = view.findViewById(R.id.layout_photo_container);
        ImageView ivDetailPhoto = view.findViewById(R.id.iv_detail_photo);
        TextView tvDetailAmount = view.findViewById(R.id.tv_detail_amount);
        TextView tvDetailCategory = view.findViewById(R.id.tv_detail_category);
        TextView tvDetailWallet = view.findViewById(R.id.tv_detail_wallet);
        TextView tvDetailTime = view.findViewById(R.id.tv_detail_time);
        TextView tvDetailNote = view.findViewById(R.id.tv_detail_note);
        MaterialButton btnDeleteTx = view.findViewById(R.id.btn_delete_tx);
        CircularProgressIndicator progressDelete = view.findViewById(R.id.progress_delete);

        // Photo
        // Khung anh luon hien vi so tien, danh muc, ghi chu nam tren khung nay
        String imageUrl = tx.getFullImageUrl();
        TextView tvDetailPlaceholder = view.findViewById(R.id.tv_detail_placeholder);
        layoutPhotoContainer.setVisibility(View.VISIBLE);
        if (imageUrl != null && !imageUrl.trim().isEmpty()) {
            tvDetailPlaceholder.setVisibility(View.GONE);
            int cornerPx = getResources().getDimensionPixelSize(R.dimen.corner_radius_card);
            Glide.with(this)
                    .load(imageUrl)
                    .transform(new RoundedCorners(cornerPx))
                    .into(ivDetailPhoto);
        } else {
            ivDetailPhoto.setImageDrawable(null);
            tvDetailPlaceholder.setText(tx.getCategoryIcon() != null ? tx.getCategoryIcon() : "💰");
            tvDetailPlaceholder.setVisibility(View.VISIBLE);
        }

        // Amount
        tvDetailAmount.setText(CurrencyUtils.formatSigned(tx.getAmount(), tx.isExpense()));
        tvDetailAmount.setTextColor(ContextCompat.getColor(requireContext(),
                tx.isExpense() ? R.color.color_expense : R.color.color_income));

        // Category & Type
        String typeLabel = tx.isExpense() ? getString(R.string.capture_type_expense) : getString(R.string.capture_type_income);
        String categoryIcon = tx.getCategoryIcon() != null ? tx.getCategoryIcon() : "💰";
        String categoryName = tx.getCategoryName() != null ? tx.getCategoryName() : "";
        tvDetailCategory.setText(categoryIcon + " " + categoryName + " · " + typeLabel);

        // Wallet
        tvDetailWallet.setText(tx.getWalletName());

        // Time
        tvDetailTime.setText(DateUtils.toDisplay(tx.getTransactionDate()));

        // Note
        if (tx.getNote() != null && !tx.getNote().trim().isEmpty()) {
            tvDetailNote.setVisibility(View.VISIBLE);
            tvDetailNote.setText(tx.getNote().trim());
        } else {
            tvDetailNote.setVisibility(View.GONE);
        }

        // Sua: mo man chup o che do sua, Home tu tai lai trong onResume khi quay ve
        View.OnClickListener openEdit = v -> {
            dismiss();
            startActivity(CaptureExpenseActivity.editIntent(requireContext(), tx));
        };
        View btnEditTx = view.findViewById(R.id.btn_edit_tx);
        btnEditTx.setOnClickListener(openEdit);
        // Ca vien "Sua" bam duoc, khong chi icon 24dp
        ((View) btnEditTx.getParent()).setOnClickListener(openEdit);

        // Add transaction for same day button (bottom)
        View btnAddTxSameDay = view.findViewById(R.id.btn_add_tx_same_day);
        if (btnAddTxSameDay != null) {
            btnAddTxSameDay.setOnClickListener(v -> {
                dismiss();
                Intent intent = new Intent(requireContext(), CaptureExpenseActivity.class);
                if (tx != null && tx.getDayKey() != null) {
                    intent.putExtra(CaptureExpenseActivity.EXTRA_PRESELECTED_DATE, tx.getDayKey());
                }
                startActivity(intent);
            });
        }

        // Delete button
        btnDeleteTx.setOnClickListener(v -> {
            String msg = tx.isExpense()
                    ? getString(R.string.home_delete_msg_expense, CurrencyUtils.format(tx.getAmount()), tx.getWalletName())
                    : getString(R.string.home_delete_msg_income, CurrencyUtils.format(tx.getAmount()), tx.getWalletName());

            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.home_delete_title)
                    .setMessage(msg)
                    .setNegativeButton(R.string.home_delete_cancel, null)
                    .setPositiveButton(R.string.home_delete_confirm, (dialog, which) -> {
                        btnDeleteTx.setEnabled(false);
                        btnDeleteTx.setText("");
                        progressDelete.setVisibility(View.VISIBLE);
                        viewModel.delete(tx.getId());
                        dismiss();
                    })
                    .show();
        });
    }
}
