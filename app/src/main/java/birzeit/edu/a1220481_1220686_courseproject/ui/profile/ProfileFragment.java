package birzeit.edu.a1220481_1220686_courseproject.ui.profile;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import birzeit.edu.a1220481_1220686_courseproject.R;
import birzeit.edu.a1220481_1220686_courseproject.database.DatabaseHelper;
import birzeit.edu.a1220481_1220686_courseproject.models.User;
import birzeit.edu.a1220481_1220686_courseproject.utils.SessionManager;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.widget.ImageView;


public class ProfileFragment extends Fragment {

    private EditText etEmail, etFirst, etLast, etOldPass, etNewPass;
    private DatabaseHelper db;
    private SessionManager session;
    private static final int REQ_PICK_IMAGE = 101;
    private ImageView imgProfile;
    private String selectedPhotoUri = null;


    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }


    @Override
    public void onViewCreated(@NonNull View v, Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

        etEmail = v.findViewById(R.id.etEmail);
        etFirst = v.findViewById(R.id.etFirstName);
        etLast = v.findViewById(R.id.etLastName);
        etOldPass = v.findViewById(R.id.etOldPassword);
        etNewPass = v.findViewById(R.id.etNewPassword);

        // ✅ Initialize imgProfile BEFORE loadUser()
        imgProfile = v.findViewById(R.id.imgProfile); // <-- MOVED HERE

        Button btnSave = v.findViewById(R.id.btnSaveProfile);
        Button btnPass = v.findViewById(R.id.btnChangePassword);

        db = new DatabaseHelper(requireContext());
        session = SessionManager.getInstance(requireContext());

        loadUser(); // <-- Now safe to call


        btnSave.setOnClickListener(x -> saveProfile());
        btnPass.setOnClickListener(x -> changePassword());

        Button btnChangePhoto = v.findViewById(R.id.btnChangePhoto);
        btnChangePhoto.setOnClickListener(x -> pickImage());
    }

    private void loadUser() {
        String email = session.getLoggedInEmail();
        if (email == null || email.isEmpty()) {
            Toast.makeText(requireContext(), "No logged user", Toast.LENGTH_SHORT).show();
            return;
        }
        Log.d("ProfileFragment", "Session email = " + session.getLoggedInEmail());


        User u = db.getUser(email);
        if (u != null) {
            etEmail.setText(u.getEmail());
            etFirst.setText(u.getFirstName());
            etLast.setText(u.getLastName());

            String photoUriStr = u.getPhotoUri();
            Log.d("ProfileFragment", "Loaded photo URI: " + photoUriStr); // <-- ADD THIS LINE

            if (photoUriStr != null && !photoUriStr.isEmpty()) {
                Uri uri = Uri.parse(photoUriStr);
                imgProfile.setImageURI(uri);
            } else {
                imgProfile.setImageResource(android.R.drawable.sym_def_app_icon); // Or clear the image
            }
        } else {
            Toast.makeText(requireContext(), "User not found in DB", Toast.LENGTH_SHORT).show();
        }
    }


    private void saveProfile() {
        String fn = etFirst.getText().toString().trim();
        String ln = etLast.getText().toString().trim();

        // First name 3-10
        if (fn.length() < 3 || fn.length() > 10) {
            etFirst.setError("First name must be 3-10 characters");
            etFirst.requestFocus();
            return;
        }

        // Last name 3-10
        if (ln.length() < 3 || ln.length() > 10) {
            etLast.setError("Last name must be 3-10 characters");
            etLast.requestFocus();
            return;
        }

        boolean ok = db.updateUserProfile(session.getLoggedInEmail(), fn, ln);
        if (ok) {
            Toast.makeText(requireContext(), "Profile updated", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(requireContext(), "Update failed", Toast.LENGTH_SHORT).show();
        }
    }


    private void changePassword() {
        String oldP = etOldPass.getText().toString().trim();
        String newP = etNewPass.getText().toString().trim();

        if (TextUtils.isEmpty(oldP)) {
            etOldPass.setError("Required");
            etOldPass.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(newP)) {
            etNewPass.setError("Required");
            etNewPass.requestFocus();
            return;
        }

        // تحقق كلمة المرور الجديدة نفس شروط التسجيل
        if (!isValidPassword(newP)) {
            etNewPass.setError("6-12 chars, 1 upper, 1 lower, 1 number");
            etNewPass.requestFocus();
            return;
        }

        // تحقق القديمة صح
        if (!db.isPasswordCorrect(session.getLoggedInEmail(), oldP)) {
            etOldPass.setError("Wrong old password");
            etOldPass.requestFocus();
            Toast.makeText(requireContext(), "Wrong old password", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean ok = db.updatePassword(session.getLoggedInEmail(), newP);
        if (ok) {
            Toast.makeText(requireContext(), "Password changed", Toast.LENGTH_SHORT).show();
            etOldPass.setText("");
            etNewPass.setText("");
        } else {
            Toast.makeText(requireContext(), "Password update failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void pickImage() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        startActivityForResult(intent, REQ_PICK_IMAGE);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQ_PICK_IMAGE && resultCode == Activity.RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                // Optional: Take persistable permission (good practice)
                final int takeFlags = data.getFlags()
                        & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                try {
                    requireContext().getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (SecurityException e) {
                    e.printStackTrace();
                }

                selectedPhotoUri = uri.toString();

                // Update the ImageView immediately
                imgProfile.setImageURI(null); // Clear first
                imgProfile.setImageURI(uri);   // Then set

                // Save to database
                db.updateUserPhoto(session.getLoggedInEmail(), selectedPhotoUri);

                Toast.makeText(requireContext(), "Photo updated", Toast.LENGTH_SHORT).show();
            }
        }
    }
    private boolean isValidPassword(String pass) {
        if (pass == null) return false;
        if (pass.length() < 6 || pass.length() > 12) return false;

        boolean hasUpper = false, hasLower = false, hasDigit = false;
        for (int i = 0; i < pass.length(); i++) {
            char c = pass.charAt(i);
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
        }
        return hasUpper && hasLower && hasDigit;
    }


    @Override
    public void onResume() {
        super.onResume();
        loadUser();
    }




}
