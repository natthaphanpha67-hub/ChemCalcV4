package com.example.chemcalc;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import java.util.HashMap;
import java.util.Map;

public class IdealGasLawActivity extends AppCompatActivity {

    // Constants
    private static final double R_CONST = 0.0821; // L·atm/(mol·K)

    // UI Elements
    private GridLayout glCalculationTarget;
    private RadioButton rbP, rbV, rbn, rbT;
    private TextInputLayout tilP, tilV, tiln, tilT;
    private TextInputEditText etP, etV, etn, etT;
    private Button btnCalculate, btnClear;
    private TextView tvResultLabel, tvResultValue;

    // Map to link RadioButtons to their corresponding InputLayouts
    private Map<Integer, TextInputLayout> inputLayoutMap;

    // The currently selected output variable (P, V, n, T)
    private String selectedOutput = "P";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Assumes your layout file is named activity_ideal_gas_law.xml
        setContentView(R.layout.activity_ideal_gas_law);

        initializeUI();
        setupInputMap();
        setupListeners();

        // Initial state setup (P is selected by default in XML)
        updateInputFieldsForSelection("P");
    }

    private void initializeUI() {
        // Radio Buttons (for selecting Output)
        glCalculationTarget = findViewById(R.id.gl_calculation_target);
        rbP = findViewById(R.id.rb_P);
        rbV = findViewById(R.id.rb_V);
        rbn = findViewById(R.id.rb_n);
        rbT = findViewById(R.id.rb_T);

        // Input Layouts
        tilP = findViewById(R.id.til_P);
        tilV = findViewById(R.id.til_V);
        tiln = findViewById(R.id.til_n);
        tilT = findViewById(R.id.til_T);

        // Input EditTexts
        etP = findViewById(R.id.et_P);
        etV = findViewById(R.id.et_V);
        etn = findViewById(R.id.et_n);
        etT = findViewById(R.id.et_T);

        // Buttons
        btnCalculate = findViewById(R.id.btn_calculate);
        btnClear = findViewById(R.id.btn_clear);

        // Result TextViews
        tvResultLabel = findViewById(R.id.tv_result_label);
        tvResultValue = findViewById(R.id.tv_result_value);
    }

    private void setupInputMap() {
        // Setup map for quick access to TextInputLayouts based on RadioButton IDs
        inputLayoutMap = new HashMap<>();
        inputLayoutMap.put(R.id.rb_P, tilP);
        inputLayoutMap.put(R.id.rb_V, tilV);
        inputLayoutMap.put(R.id.rb_n, tiln);
        inputLayoutMap.put(R.id.rb_T, tilT);
    }

    private void setupListeners() {
        // Listener for RadioButtons (P, V, n, T)
        View.OnClickListener radioClickListener = v -> {
            // Uncheck all other radio buttons manually since we used GridLayout instead of RadioGroup
            for (int i = 0; i < glCalculationTarget.getChildCount(); i++) {
                View child = glCalculationTarget.getChildAt(i);
                if (child instanceof RadioButton) {
                    ((RadioButton) child).setChecked(false);
                }
            }
            ((RadioButton) v).setChecked(true);

            // Determine selected output variable
            if (v.getId() == R.id.rb_P) {
                selectedOutput = "P";
            } else if (v.getId() == R.id.rb_V) {
                selectedOutput = "V";
            } else if (v.getId() == R.id.rb_n) {
                selectedOutput = "n";
            } else if (v.getId() == R.id.rb_T) {
                selectedOutput = "T";
            }

            // Update UI based on selection
            updateInputFieldsForSelection(selectedOutput);
        };

        rbP.setOnClickListener(radioClickListener);
        rbV.setOnClickListener(radioClickListener);
        rbn.setOnClickListener(radioClickListener);
        rbT.setOnClickListener(radioClickListener);


        // Calculate Button Listener
        btnCalculate.setOnClickListener(v -> calculateIdealGasLaw());

        // Clear Button Listener
        btnClear.setOnClickListener(v -> clearAllInputs());
    }

    /**
     * Toggles the enabled state of all input fields. The selected output field is disabled.
     */
    private void updateInputFieldsForSelection(String outputVariable) {
        // List of all input fields
        TextInputLayout[] allInputs = {tilP, tilV, tiln, tilT};
        TextInputEditText[] allEditTexts = {etP, etV, etn, etT};

        // Enable all inputs first
        for (TextInputLayout til : allInputs) {
            til.getEditText().setEnabled(true);
            til.getEditText().setText(""); // Clear text when re-enabling
        }

        // Disable the selected output field
        switch (outputVariable) {
            case "P":
                tilP.getEditText().setEnabled(false);
                break;
            case "V":
                tilV.getEditText().setEnabled(false);
                break;
            case "n":
                tiln.getEditText().setEnabled(false);
                break;
            case "T":
                tilT.getEditText().setEnabled(false);
                break;
        }

        // Clear result - แก้ปัญหา 'แดง' โดยใช้ String โดยตรง
        tvResultLabel.setText("ผลลัพธ์จะปรากฏที่นี่");
        tvResultValue.setText("0.00 Unit");
    }

    /**
     * Clears all input fields and resets the result area.
     */
    private void clearAllInputs() {
        etP.setText("");
        etV.setText("");
        etn.setText("");
        etT.setText("");

        // Clear result - แก้ปัญหา 'แดง' โดยใช้ String โดยตรง
        tvResultLabel.setText("ผลลัพธ์จะปรากฏที่นี่");
        tvResultValue.setText("0.00 Unit");

        // Also ensure the disabled field is cleared
        updateInputFieldsForSelection(selectedOutput);
    }

    /**
     * Parses input and performs the ideal gas law calculation (PV = nRT).
     */
    private void calculateIdealGasLaw() {
        // 1. Get and validate inputs from all enabled fields
        Double P = getInputValue(etP);
        Double V = getInputValue(etV);
        Double n = getInputValue(etn);
        Double T = getInputValue(etT);

        // 2. Check for missing input (only 3 of 4 must be provided)
        int requiredCount = 3;
        int providedCount = 0;

        if (P != null) providedCount++;
        if (V != null) providedCount++;
        if (n != null) providedCount++;
        if (T != null) providedCount++;

        // Since one field is always disabled, we only check if the 3 required fields are provided.
        // If the disabled field (output) is the only one missing, we proceed.
        // We rely on the fact that the disabled field's value will be null here.

        // Check how many of the three necessary inputs are missing.
        int missingInputCount = 0;
        if (selectedOutput.equals("P") && (V == null || n == null || T == null)) missingInputCount++;
        else if (selectedOutput.equals("V") && (P == null || n == null || T == null)) missingInputCount++;
        else if (selectedOutput.equals("n") && (P == null || V == null || T == null)) missingInputCount++;
        else if (selectedOutput.equals("T") && (P == null || V == null || n == null)) missingInputCount++;

        // A more direct check: count the non-null inputs among the three required ones.
        int actualProvidedCount = 0;
        if (!selectedOutput.equals("P") && P != null) actualProvidedCount++;
        if (!selectedOutput.equals("V") && V != null) actualProvidedCount++;
        if (!selectedOutput.equals("n") && n != null) actualProvidedCount++;
        if (!selectedOutput.equals("T") && T != null) actualProvidedCount++;


        if (actualProvidedCount < requiredCount) {
            Toast.makeText(this, "กรุณากรอกค่าให้ครบ 3 ตัวแปรที่เหลือ", Toast.LENGTH_LONG).show();
            return;
        }

        // 3. Perform calculation based on the selected output
        double result = 0.0;
        String unit = "";

        try {
            switch (selectedOutput) {
                case "P": // P = nRT / V
                    if (V == 0) throw new ArithmeticException("V cannot be zero.");
                    result = (n * R_CONST * T) / V;
                    unit = "atm";
                    tvResultLabel.setText("ความดัน P");
                    break;
                case "V": // V = nRT / P
                    if (P == 0) throw new ArithmeticException("P cannot be zero.");
                    result = (n * R_CONST * T) / P;
                    unit = "L";
                    tvResultLabel.setText("ปริมาตร V");
                    break;
                case "n": // n = PV / RT
                    if (T == 0) throw new ArithmeticException("T (K) cannot be zero.");
                    result = (P * V) / (R_CONST * T);
                    unit = "mol";
                    tvResultLabel.setText("จำนวนโมล n");
                    break;
                case "T": // T = PV / nR
                    if (n == 0) throw new ArithmeticException("n cannot be zero.");
                    result = (P * V) / (n * R_CONST);
                    unit = "K";
                    tvResultLabel.setText("อุณหภูมิ T");
                    break;
            }

            // 4. Display result
            String formattedResult = String.format("%.3f %s", result, unit);
            tvResultValue.setText(formattedResult);

        } catch (NullPointerException e) {
            // Catches error if one of the required values is still null (e.g., division by null)
            Toast.makeText(this, "กรุณากรอกค่าให้ครบถ้วนและถูกต้อง", Toast.LENGTH_LONG).show();
        } catch (ArithmeticException e) {
            // Catches division by zero
            Toast.makeText(this, "ค่าตัวหารต้องไม่เป็นศูนย์ หรืออุณหภูมิต้องไม่เป็นศูนย์เคลวิน", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Helper method to safely parse input text to Double, returns null if invalid.
     */
    private Double getInputValue(TextInputEditText editText) {
        String text = editText.getText().toString();
        if (TextUtils.isEmpty(text)) {
            return null;
        }
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            // Should not happen if inputType="numberDecimal", but good practice
            return null;
        }
    }
}
