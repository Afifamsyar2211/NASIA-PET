# NASIA - Pet Care Management App

A comprehensive Android application for managing pet care services, bookings, inventory, and user interactions. NASIA provides both user and admin interfaces for seamless pet service management.

## 📱 Features

### User Features
- **Pet Management**: Add, view, and manage your pets
- **Service Booking**: Browse and book pet care services
- **Shopping**: Purchase pet products and supplies
- **Order Tracking**: View order history and status
- **Voucher System**: Apply and manage discount vouchers
- **User Profile**: Manage account settings and preferences
- **Ratings & Reviews**: Leave feedback on services
- **Notifications**: Get updates on bookings and orders

### Admin Features
- **Dashboard Analytics**: View key metrics and statistics
- **Product Management**: Add, edit, and manage inventory
- **User Management**: Monitor and manage user accounts
- **Booking Management**: Track and manage service bookings
- **Voucher Management**: Create and manage promotional vouchers
- **Inventory Control**: Monitor stock levels and supplies

## 🛠️ Tech Stack

- **Language**: Java
- **Platform**: Android
- **Build Tool**: Gradle
- **Minimum SDK**: Android API 21+
- **Backend**: Firebase (Authentication & Database)
- **Architecture Pattern**: Activity-based with adapter pattern

## 📁 Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/example/nasia/    # Source code
│   │   │   ├── Activities             # UI screens
│   │   │   ├── Adapters               # RecyclerView adapters
│   │   │   └── Models                 # Data classes
│   │   ├── res/                       # Resources (layouts, drawables, strings)
│   │   └── AndroidManifest.xml        # App manifest
│   ├── androidTest/                   # Instrumented tests
│   └── test/                          # Unit tests
├── build.gradle.kts                   # App-level build config
└── google-services.json               # Firebase configuration
```

## 🚀 Getting Started

### Prerequisites
- Android Studio (latest version)
- Java Development Kit (JDK 11+)
- Android SDK (API 21+)
- Gradle 8.0+

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/Afifamsyar2211/NASIA-PET.git
   cd NASIA-PET
   ```

2. **Open in Android Studio**
   - File → Open → Select the project directory
   - Let Gradle sync automatically

3. **Configure Firebase**
   - Create a Firebase project at [console.firebase.google.com](https://console.firebase.google.com)
   - Download `google-services.json` from Firebase Console
   - Place it in `app/` directory

4. **Run the app**
   - Connect an Android device or open an emulator
   - Click **Run** or press `Shift + F10`

## 📦 Key Dependencies

- **Firebase Auth**: User authentication
- **Firebase Firestore**: Real-time database
- **Firebase Storage**: File storage (images, documents)
- **Material Design**: UI components

## 🔐 Security Notes

- `google-services.json` contains sensitive API credentials
- Never commit this file to version control
- Keep local copy for development only
- Regenerate API keys if accidentally exposed

## 📋 Build & Compile

```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Run tests
./gradlew test
```

## 🧪 Testing

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Run instrumented tests
./gradlew connectedAndroidTest
```

## 🤝 Contributing

1. Create a new branch for your feature
2. Commit changes with clear messages
3. Push to your branch
4. Submit a Pull Request

## 📄 License

This project is proprietary. All rights reserved.

## 👥 Authors

- **Afifamsyar2211** - Initial Development

## 📞 Support

For issues, questions, or suggestions, please open an issue on GitHub or contact the development team.

## 🗺️ Roadmap

- [ ] Payment gateway integration
- [ ] Real-time chat support
- [ ] Loyalty points system
- [ ] Advanced analytics dashboard
- [ ] Push notifications improvement
- [ ] Multi-language support
- [ ] Offline functionality

---

**Last Updated**: June 2026
