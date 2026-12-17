import SwiftUI

struct SignInView: View {
    @EnvironmentObject private var model: AppModel
    @State private var email = ""
    @State private var password = ""

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                Text("Skyweb")
                    .font(.skywebHeadline)
                    .foregroundColor(Skyweb.text)
                Text("Your world, briefed every morning.")
                    .font(.skywebBody)
                    .foregroundColor(Skyweb.muted)
                    .padding(.top, 4)

                SkywebTextField(placeholder: "Email", text: $email, keyboard: .emailAddress)
                    .textContentType(.username)
                    .padding(.top, 32)
                SkywebTextField(placeholder: "Password", text: $password, isSecure: true)
                    .textContentType(.password)
                    .padding(.top, 12)

                if let error = model.authError {
                    Text(error)
                        .font(.skywebBody)
                        .foregroundColor(Skyweb.accent)
                        .padding(.top, 10)
                }
                if let info = model.authInfo {
                    Text(info)
                        .font(.skywebBody)
                        .foregroundColor(Skyweb.muted)
                        .padding(.top, 10)
                }

                if model.authLoading {
                    ProgressView()
                        .tint(Skyweb.accent)
                        .frame(maxWidth: .infinity)
                        .padding(.top, 20)
                } else {
                    PrimaryButton(title: "Sign in") {
                        model.signIn(email: email.trimmingCharacters(in: .whitespaces), password: password)
                    }
                    .padding(.top, 20)

                    Button("Create an account") {
                        model.signUp(email: email.trimmingCharacters(in: .whitespaces), password: password)
                    }
                    .foregroundColor(Skyweb.accent)
                    .padding(.top, 20)

                    Button("Continue as guest") { model.continueAsGuest() }
                        .foregroundColor(Skyweb.muted)
                        .padding(.top, 16)
                }
            }
            .padding(.horizontal, 20)
            .padding(.top, 48)
            .padding(.bottom, 24)
        }
        .skywebScreen()
    }
}
