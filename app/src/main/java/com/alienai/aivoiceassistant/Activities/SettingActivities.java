package com.alienai.aivoiceassistant.Activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import com.alienai.aivoiceassistant.Adapters.FAQsAdapter;
import com.alienai.aivoiceassistant.Models.FAQsModel;
import com.alienai.aivoiceassistant.R;
import com.alienai.aivoiceassistant.databinding.ActivitySettingActivitiesBinding;

import java.util.ArrayList;

public class SettingActivities extends AppCompatActivity {

    ActivitySettingActivitiesBinding binding;


    // languages array
    String[] languagesList = {"Change Language", "Afrikaans (South Africa)", "Amharic (Ethiopia)", "Arabic (United Arab Emirates)",
            "Arabic (Bahrain)", "Arabic (Algeria)", "Arabic (Egypt)", "Arabic (Israel)", "Arabic (Iraq)", "Arabic (Jordan)",
            "Arabic (Kuwait)", "Arabic (Lebanon)", "Arabic (Libya)", "Arabic (Morocco)", "Arabic (Oman)", "Arabic (Palestinian Authority)",
            "Arabic (Qatar)", "Arabic (Saudi Arabia)", "Arabic (Syria)", "Arabic (Tunisia)", "Arabic (Yemen)", "Azerbaijani (Latin, Azerbaijan)",
            "Bulgarian (Bulgaria)", "Bengali (India)", "Bosnian (Bosnia and Herzegovina)", "Catalan", "Czech (Czechia)", "Welsh (United Kingdom)",
            "Danish (Denmark)", "German (Austria)", "German (Switzerland)", "German (Germany)", "Greek (Greece)", "English (Australia)",
            "English (Canada)", "English (United Kingdom)", "English (Ghana)", "English (Hong Kong SAR)", "English (Ireland)", "English (India)",
            "English (Kenya)", "English (Nigeria)", "English (New Zealand)", "English (Philippines)", "English (Singapore)", "English (Tanzania)",
            "English (United States)", "English (South Africa)", "Spanish (Argentina)", "Spanish (Bolivia)", "Spanish (Chile)", "Spanish (Colombia)",
            "Spanish (Costa Rica)", "Spanish (Cuba)", "Spanish (Dominican Republic)", "Spanish (Ecuador)", "Spanish (Spain)", "Spanish (Equatorial Guinea)",
            "Spanish (Guatemala)", "Spanish (Honduras)", "Spanish (Mexico)", "Spanish (Nicaragua)", "Spanish (Panama)", "Spanish (Peru)",
            "Spanish (Puerto Rico)", "Spanish (Paraguay)", "Spanish (El Salvador)", "Spanish (United States)", "Spanish (Uruguay)", "Spanish (Venezuela)",
            "Estonian (Estonia)", "Basque", "Persian (Iran)", "Finnish (Finland)", "Filipino (Philippines)", "French (Belgium)", "French (Canada)",
            "French (Switzerland)", "French (France)", "Irish (Ireland)", "Galician", "Gujarati (India)", "Hebrew (Israel)", "Hindi (India)",
            "Croatian (Croatia)", "Hungarian (Hungary)", "Armenian (Armenia)", "Indonesian (Indonesia)", "Icelandic (Iceland)", "Italian (Switzerland)",
            "Italian (Italy)", "Japanese (Japan)", "Javanese (Latin, Indonesia)", "Georgian (Georgia)", "Kazakh (Kazakhstan)", "Khmer (Cambodia)",
            "Kannada (India)", "Korean (Korea)", "Lao (Laos)", "Lithuanian (Lithuania)", "Latvian (Latvia)", "Macedonian (North Macedonia)",
            "Malayalam (India)", "Mongolian (Mongolia)", "Marathi (India)", "Malay (Malaysia)", "Maltese (Malta)", "Burmese (Myanmar)",
            "Norwegian Bokmål (Norway)", "Nepali (Nepal)", "Dutch (Belgium)", "Dutch (Netherlands)", "Punjabi (India)", "Polish (Poland)",
            "Pashto (Afghanistan)", "Portuguese (Brazil)", "Portuguese (Portugal)", "Romanian (Romania)", "Russian (Russia)", "Sinhala (Sri Lanka)",
            "Slovak (Slovakia)", "Slovenian (Slovenia)", "Somali (Somalia)", "Albanian (Albania)", "Serbian (Cyrillic, Serbia)", "Swedish (Sweden)",
            "Swahili (Kenya)", "Swahili (Tanzania)", "Tamil (India)", "Telugu (India)", "Thai (Thailand)", "Turkish (Türkiye)", "Ukrainian (Ukraine)",
            "Urdu (Pakistan)", "Uzbek (Latin, Uzbekistan)", "Vietnamese (Vietnam)", "Chinese (Wu, Simplified)", "Chinese (Cantonese, Simplified)",
            "Chinese (Mandarin, Simplified)", "Chinese (Jilu Mandarin, Simplified)", "Chinese (Southwestern Mandarin, Simplified)", "Chinese (Cantonese, Traditional)",
            "Chinese (Taiwanese Mandarin, Traditional)", "Zulu (South Africa)"};

    SharedPreferences sharedPreferences;
    SharedPreferences.Editor editor;

    String[] inputTypes = {"Auto Input", "Manual Input"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingActivitiesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.backArrow.setOnClickListener(v -> {
            Intent intent = new Intent(SettingActivities.this, NavigationDrawerActivity.class);
            startActivity(intent);
            finish();
        });

        sharedPreferences = getSharedPreferences("voiceAI", MODE_PRIVATE);
        editor = sharedPreferences.edit();

        languageZero();
        inputZero();

        // setting an array and adapter for languages spinner
        ArrayAdapter<String> languagesAdapter = new ArrayAdapter<>(SettingActivities.this, android.R.layout.simple_spinner_item, languagesList);
        languagesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.languageSpinner.setAdapter(languagesAdapter);

        // setting an array and adapter for input types spinner
        ArrayAdapter<String> inputTypesAdapter = new ArrayAdapter<>(SettingActivities.this, android.R.layout.simple_spinner_item, inputTypes);
        inputTypesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.inputSpinner.setAdapter(inputTypesAdapter);


        binding.languageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                getLanguageCode(languagesList[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        binding.inputSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                getInputType(inputTypes[position]);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });


        // seeting arryalist for FAQs
        ArrayList<FAQsModel> arrayList = new ArrayList<>();
        arrayList.add(new FAQsModel("Why Voice AI is Paid?", "We pay for using ChatGPT's GPT 4 Model, so the app costs money because we have to pay for each word we use. However, there's a free trial available so you can try out the app before deciding whether to buy the full version."));
        arrayList.add(new FAQsModel("What is the price of the premium version?", "There are three subscription options to choose from: weekly, monthly, and yearly. The weekly plan is priced at $5.99, the monthly plan at $11.99, and the yearly plan at $99.99."));
        arrayList.add(new FAQsModel("What is Auto Input?", "In Auto Input, the AI listens to your voice and provides a response automatically. You don't need to click on any microphone icons; simply speak your question, and the Voice AI will respond accordingly."));
        arrayList.add(new FAQsModel("What is Manual Input?", "In Manual Input mode, you need to click on the microphone icon to speak and ask a question. After that, the AI will respond to you. Once the AI has provided the response, you need to click on the microphone icon again to speak and ask another question to the Voice AI."));
//        arrayList.add(new FAQsModel("What is an AI Art Generator tool?", "We utilize DALL:E-3, the newest AI Art Generator Model developed by OpenAI. This model can generate realistic images based on various prompts. To use DALL:E-3, you need to purchase credits. However, we've also allocated some free credits for you to evaluate the quality of the AI Art Generator."));
        arrayList.add(new FAQsModel("What is the number of languages that Voice AI can support?", "The Voice AI is capable of supporting over 140+ languages."));

        FAQsAdapter adapter = new FAQsAdapter(arrayList, SettingActivities.this);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);

        binding.faqRecycler.setAdapter(adapter);
        binding.faqRecycler.setLayoutManager(layoutManager);

    }

    private void getInputType(String inputType) {
        if (inputType.equals("Manual Input")) {
            editor.putString("inputType", "manual");
            editor.apply();
        } else {
            editor.putString("inputType", "auto");
            editor.apply();
        }
    }

    private void inputZero() {
        String getInputType = sharedPreferences.getString("inputType", "");

        if (getInputType.equals("manual")) {
            inputTypes[0] = "Manual Input";
            inputTypes[1] = "Auto Input";
        } else if (getInputType.equals("auto")) {
            inputTypes[0] = "Auto Input";
            inputTypes[1] = "Manual Input";

        }
    }

    private void getLanguageCode(String language) {
        switch (language) {
            case "Afrikaans (South Africa)":
                editor.putString("language", "af-ZA");
                break;
            case "Amharic (Ethiopia)":
                editor.putString("language", "am-ET");
                break;
            case "Arabic (United Arab Emirates)":
                editor.putString("language", "ar-AE");
                break;
            case "Arabic (Bahrain)":
                editor.putString("language", "ar-BH");
                break;
            case "Arabic (Algeria)":
                editor.putString("language", "ar-DZ");
                break;
            case "Arabic (Egypt)":
                editor.putString("language", "ar-EG");
                break;
            case "Arabic (Israel)":
                editor.putString("language", "ar-IL");
                break;
            case "Arabic (Iraq)":
                editor.putString("language", "ar-IQ");
                break;
            case "Arabic (Jordan)":
                editor.putString("language", "ar-JO");
                break;
            case "Arabic (Kuwait)":
                editor.putString("language", "ar-KW");
                break;
            case "Arabic (Lebanon)":
                editor.putString("language", "ar-LB");
                break;
            case "Arabic (Libya)":
                editor.putString("language", "ar-LY");
                break;
            case "Arabic (Morocco)":
                editor.putString("language", "ar-MA");
                break;
            case "Arabic (Oman)":
                editor.putString("language", "ar-OM");
                break;
            case "Arabic (Palestinian Authority)":
                editor.putString("language", "ar-PS");
                break;
            case "Arabic (Qatar)":
                editor.putString("language", "ar-QA");
                break;
            case "Arabic (Saudi Arabia)":
                editor.putString("language", "ar-SA");
                break;
            case "Arabic (Syria)":
                editor.putString("language", "ar-SY");
                break;
            case "Arabic (Tunisia)":
                editor.putString("language", "ar-TN");
                break;
            case "Arabic (Yemen)":
                editor.putString("language", "ar-YE");
                break;
            case "Azerbaijani (Latin, Azerbaijan)":
                editor.putString("language", "az-AZ-Latn");
                break;
            case "Bulgarian (Bulgaria)":
                editor.putString("language", "bg-BG");
                break;
            case "Bengali (India)":
                editor.putString("language", "bn-IN");
                break;
            case "Bosnian (Bosnia and Herzegovina)":
                editor.putString("language", "bs-BA");
                break;
            case "Catalan":
                editor.putString("language", "ca-ES");
                break;
            case "Czech (Czechia)":
                editor.putString("language", "cs-CZ");
                break;
            case "Welsh (United Kingdom)":
                editor.putString("language", "cy-GB");
                break;
            case "Danish (Denmark)":
                editor.putString("language", "da-DK");
                break;
            case "German (Austria)":
                editor.putString("language", "de-AT");
                break;
            case "German (Switzerland)":
                editor.putString("language", "de-CH");
                break;
            case "German (Germany)":
                editor.putString("language", "de-DE");
                break;
            case "Greek (Greece)":
                editor.putString("language", "el-GR");
                break;
            case "English (Australia)":
                editor.putString("language", "en-AU");
                break;
            case "English (Canada)":
                editor.putString("language", "en-CA");
                break;
            case "English (United Kingdom)":
                editor.putString("language", "en-GB");
                break;
            case "English (Ghana)":
                editor.putString("language", "en-GH");
                break;
            case "English (Hong Kong SAR)":
                editor.putString("language", "en-HK");
                break;
            case "English (Ireland)":
                editor.putString("language", "en-IE");
                break;
            case "English (India)":
                editor.putString("language", "en-IN");
                break;
            case "English (Kenya)":
                editor.putString("language", "en-KE");
                break;
            case "English (Nigeria)":
                editor.putString("language", "en-NG");
                break;
            case "English (New Zealand)":
                editor.putString("language", "en-NZ");
                break;
            case "English (Philippines)":
                editor.putString("language", "en-PH");
                break;
            case "English (Singapore)":
                editor.putString("language", "en-SG");
                break;
            case "English (Tanzania)":
                editor.putString("language", "en-TZ");
                break;
            case "English (United States)":
                editor.putString("language", "en-US");
                break;
            case "English (South Africa)":
                editor.putString("language", "en-ZA");
                break;
            case "Spanish (Argentina)":
                editor.putString("language", "es-AR");
                break;
            case "Spanish (Bolivia)":
                editor.putString("language", "es-BO");
                break;
            case "Spanish (Chile)":
                editor.putString("language", "es-CL");
                break;
            case "Spanish (Colombia)":
                editor.putString("language", "es-CO");
                break;
            case "Spanish (Costa Rica)":
                editor.putString("language", "es-CR");
                break;
            case "Spanish (Cuba)":
                editor.putString("language", "es-CU");
                break;
            case "Spanish (Dominican Republic)":
                editor.putString("language", "es-DO");
                break;
            case "Spanish (Ecuador)":
                editor.putString("language", "es-EC");
                break;
            case "Spanish (Spain)":
                editor.putString("language", "es-ES");
                break;
            case "Spanish (Equatorial Guinea)":
                editor.putString("language", "es-GQ");
                break;
            case "Spanish (Guatemala)":
                editor.putString("language", "es-GT");
                break;
            case "Spanish (Honduras)":
                editor.putString("language", "es-HN");
                break;
            case "Spanish (Mexico)":
                editor.putString("language", "es-MX");
                break;
            case "Spanish (Nicaragua)":
                editor.putString("language", "es-NI");
                break;
            case "Spanish (Panama)":
                editor.putString("language", "es-PA");
                break;
            case "Spanish (Peru)":
                editor.putString("language", "es-PE");
                break;
            case "Spanish (Puerto Rico)":
                editor.putString("language", "es-PR");
                break;
            case "Spanish (Paraguay)":
                editor.putString("language", "es-PY");
                break;
            case "Spanish (El Salvador)":
                editor.putString("language", "es-SV");
                break;
            case "Spanish (United States)":
                editor.putString("language", "es-US");
                break;
            case "Spanish (Uruguay)":
                editor.putString("language", "es-UY");
                break;
            case "Spanish (Venezuela)":
                editor.putString("language", "es-VE");
                break;
            case "Estonian (Estonia)":
                editor.putString("language", "et-EE");
                break;
            case "Basque":
                editor.putString("language", "eu-ES");
                break;
            case "Persian (Iran)":
                editor.putString("language", "fa-IR");
                break;
            case "Finnish (Finland)":
                editor.putString("language", "fi-FI");
                break;
            case "Filipino (Philippines)":
                editor.putString("language", "fil-PH");
                break;
            case "French (Belgium)":
                editor.putString("language", "fr-BE");
                break;
            case "French (Canada)":
                editor.putString("language", "fr-CA");
                break;
            case "French (Switzerland)":
                editor.putString("language", "fr-CH");
                break;
            case "French (France)":
                editor.putString("language", "fr-FR");
                break;
            case "Irish (Ireland)":
                editor.putString("language", "ga-IE");
                break;
            case "Galician":
                editor.putString("language", "gl-ES");
                break;
            case "Gujarati (India)":
                editor.putString("language", "gu-IN");
                break;
            case "Hebrew (Israel)":
                editor.putString("language", "he-IL");
                break;
            case "Hindi (India)":
                editor.putString("language", "hi-IN");
                break;
            case "Croatian (Croatia)":
                editor.putString("language", "hr-HR");
                break;
            case "Hungarian (Hungary)":
                editor.putString("language", "hu-HU");
                break;
            case "Armenian (Armenia)":
                editor.putString("language", "hy-AM");
                break;
            case "Indonesian (Indonesia)":
                editor.putString("language", "id-ID");
                break;
            case "Icelandic (Iceland)":
                editor.putString("language", "is-IS");
                break;
            case "Italian (Switzerland)":
                editor.putString("language", "it-CH");
                break;
            case "Italian (Italy)":
                editor.putString("language", "it-IT");
                break;
            case "Japanese (Japan)":
                editor.putString("language", "ja-JP");
                break;
            case "Javanese (Latin, Indonesia)":
                editor.putString("language", "jv-ID");
                break;
            case "Georgian (Georgia)":
                editor.putString("language", "ka-GE");
                break;
            case "Kazakh (Kazakhstan)":
                editor.putString("language", "kk-KZ");
                break;
            case "Khmer (Cambodia)":
                editor.putString("language", "km-KH");
                break;
            case "Kannada (India)":
                editor.putString("language", "kn-IN");
                break;
            case "Korean (Korea)":
                editor.putString("language", "ko-KR");
                break;
            case "Lao (Laos)":
                editor.putString("language", "lo-LA");
                break;
            case "Lithuanian (Lithuania)":
                editor.putString("language", "lt-LT");
                break;
            case "Latvian (Latvia)":
                editor.putString("language", "lv-LV");
                break;
            case "Macedonian (North Macedonia)":
                editor.putString("language", "mk-MK");
                break;
            case "Malayalam (India)":
                editor.putString("language", "ml-IN");
                break;
            case "Mongolian (Mongolia)":
                editor.putString("language", "mn-MN");
                break;
            case "Marathi (India)":
                editor.putString("language", "mr-IN");
                break;
            case "Malay (Malaysia)":
                editor.putString("language", "ms-MY");
                break;
            case "Maltese (Malta)":
                editor.putString("language", "mt-MT");
                break;
            case "Burmese (Myanmar)":
                editor.putString("language", "my-MM");
                break;
            case "Norwegian Bokmål (Norway)":
                editor.putString("language", "nb-NO");
                break;
            case "Nepali (Nepal)":
                editor.putString("language", "ne-NP");
                break;
            case "Dutch (Belgium)":
                editor.putString("language", "nl-BE");
                break;
            case "Dutch (Netherlands)":
                editor.putString("language", "nl-NL");
                break;
            case "Punjabi (India)":
                editor.putString("language", "pa-IN");
                break;
            case "Polish (Poland)":
                editor.putString("language", "pl-PL");
                break;
            case "Pashto (Afghanistan)":
                editor.putString("language", "ps-AF");
                break;
            case "Portuguese (Brazil)":
                editor.putString("language", "pt-BR");
                break;
            case "Portuguese (Portugal)":
                editor.putString("language", "pt-PT");
                break;
            case "Romanian (Romania)":
                editor.putString("language", "ro-RO");
                break;
            case "Russian (Russia)":
                editor.putString("language", "ru-RU");
                break;
            case "Sinhala (Sri Lanka)":
                editor.putString("language", "si-LK");
                break;
            case "Slovak (Slovakia)":
                editor.putString("language", "sk-SK");
                break;
            case "Slovenian (Slovenia)":
                editor.putString("language", "sl-SI");
                break;
            case "Somali (Somalia)":
                editor.putString("language", "so-SO");
                break;
            case "Albanian (Albania)":
                editor.putString("language", "sq-AL");
                break;
            case "Serbian (Cyrillic, Serbia)":
                editor.putString("language", "sr-RS");
                break;
            case "Swedish (Sweden)":
                editor.putString("language", "sv-SE");
                break;
            case "Swahili (Kenya)":
                editor.putString("language", "sw-KE");
                break;
            case "Swahili (Tanzania)":
                editor.putString("language", "sw-TZ");
                break;
            case "Tamil (India)":
                editor.putString("language", "ta-IN");
                break;
            case "Telugu (India)":
                editor.putString("language", "te-IN");
                break;
            case "Thai (Thailand)":
                editor.putString("language", "th-TH");
                break;
            case "Turkish (Türkiye)":
                editor.putString("language", "tr-TR");
                break;
            case "Ukrainian (Ukraine)":
                editor.putString("language", "uk-UA");
                break;
            case "Urdu (Pakistan)":
                editor.putString("language", "ur-IN");
                break;
            case "Uzbek (Latin, Uzbekistan)":
                editor.putString("language", "uz-UZ");
                break;
            case "Vietnamese (Vietnam)":
                editor.putString("language", "vi-VN");
                break;
            case "Chinese (Wu, Simplified)":
                editor.putString("language", "wuu-CN");
                break;
            case "Chinese (Cantonese, Simplified)":
                editor.putString("language", "yue-CN");
                break;
            case "Chinese (Mandarin, Simplified)":
                editor.putString("language", "zh-CN");
                break;
            case "Chinese (Jilu Mandarin, Simplified)":
                editor.putString("language", "zh-CN-shandong");
                break;
            case "Chinese (Southwestern Mandarin, Simplified)":
                editor.putString("language", "zh-CN-sichuan");
                break;
            case "Chinese (Cantonese, Traditional)":
                editor.putString("language", "zh-HK");
                break;
            case "Chinese (Taiwanese Mandarin, Traditional)":
                editor.putString("language", "zh-TW");
                break;
            case "Zulu (South Africa)":
                editor.putString("language", "zu-ZA");
                break;
            default:
                editor.putString("language", "en-US");
                break;
        }
        editor.apply();
    }

    private void languageZero() {
        String languageCode = sharedPreferences.getString("language", "");
        switch (languageCode) {
            case "af-ZA":
                languagesList[0] = "Afrikaans (South Africa)";
                break;
            case "am-ET":
                languagesList[0] = "Amharic (Ethiopia)";
                break;
            case "ar-AE":
                languagesList[0] = "Arabic (United Arab Emirates)";
                break;
            case "ar-BH":
                languagesList[0] = "Arabic (Bahrain)";
                break;
            case "ar-DZ":
                languagesList[0] = "Arabic (Algeria)";
                break;
            case "ar-EG":
                languagesList[0] = "Arabic (Egypt)";
                break;
            case "ar-IL":
                languagesList[0] = "Arabic (Israel)";
                break;
            case "ar-IQ":
                languagesList[0] = "Arabic (Iraq)";
                break;
            case "ar-JO":
                languagesList[0] = "Arabic (Jordan)";
                break;
            case "ar-KW":
                languagesList[0] = "Arabic (Kuwait)";
                break;
            case "ar-LB":
                languagesList[0] = "Arabic (Lebanon)";
                break;
            case "ar-LY":
                languagesList[0] = "Arabic (Libya)";
                break;
            case "ar-MA":
                languagesList[0] = "Arabic (Morocco)";
                break;
            case "ar-OM":
                languagesList[0] = "Arabic (Oman)";
                break;
            case "ar-PS":
                languagesList[0] = "Arabic (Palestinian Authority)";
                break;
            case "ar-QA":
                languagesList[0] = "Arabic (Qatar)";
                break;
            case "ar-SA":
                languagesList[0] = "Arabic (Saudi Arabia)";
                break;
            case "ar-SY":
                languagesList[0] = "Arabic (Syria)";
                break;
            case "ar-TN":
                languagesList[0] = "Arabic (Tunisia)";
                break;
            case "ar-YE":
                languagesList[0] = "Arabic (Yemen)";
                break;
            case "az-Latn-AZ":
                languagesList[0] = "Azerbaijani (Latin, Azerbaijan)";
                break;
            case "bg-BG":
                languagesList[0] = "Bulgarian (Bulgaria)";
                break;
            case "bn-IN":
                languagesList[0] = "Bengali (India)";
                break;
            case "bs-Latn-BA":
                languagesList[0] = "Bosnian (Bosnia and Herzegovina)";
                break;
            case "ca-ES":
                languagesList[0] = "Catalan";
                break;
            case "cs-CZ":
                languagesList[0] = "Czech (Czechia)";
                break;
            case "cy-GB":
                languagesList[0] = "Welsh (United Kingdom)";
                break;
            case "da-DK":
                languagesList[0] = "Danish (Denmark)";
                break;
            case "de-AT":
                languagesList[0] = "German (Austria)";
                break;
            case "de-CH":
                languagesList[0] = "German (Switzerland)";
                break;
            case "de-DE":
                languagesList[0] = "German (Germany)";
                break;
            case "el-GR":
                languagesList[0] = "Greek (Greece)";
                break;
            case "en-AU":
                languagesList[0] = "English (Australia)";
                break;
            case "en-CA":
                languagesList[0] = "English (Canada)";
                break;
            case "en-GB":
                languagesList[0] = "English (United Kingdom)";
                break;
            case "en-GH":
                languagesList[0] = "English (Ghana)";
                break;
            case "en-HK":
                languagesList[0] = "English (Hong Kong SAR)";
                break;
            case "en-IE":
                languagesList[0] = "English (Ireland)";
                break;
            case "en-IN":
                languagesList[0] = "English (India)";
                break;
            case "en-KE":
                languagesList[0] = "English (Kenya)";
                break;
            case "en-NG":
                languagesList[0] = "English (Nigeria)";
                break;
            case "en-NZ":
                languagesList[0] = "English (New Zealand)";
                break;
            case "en-PH":
                languagesList[0] = "English (Philippines)";
                break;
            case "en-SG":
                languagesList[0] = "English (Singapore)";
                break;
            case "en-TZ":
                languagesList[0] = "English (Tanzania)";
                break;
            case "en-US":
                languagesList[0] = "English (United States)";
                break;
            case "en-ZA":
                languagesList[0] = "English (South Africa)";
                break;
            case "es-AR":
                languagesList[0] = "Spanish (Argentina)";
                break;
            case "es-BO":
                languagesList[0] = "Spanish (Bolivia)";
                break;
            case "es-CL":
                languagesList[0] = "Spanish (Chile)";
                break;
            case "es-CO":
                languagesList[0] = "Spanish (Colombia)";
                break;
            case "es-CR":
                languagesList[0] = "Spanish (Costa Rica)";
                break;
            case "es-CU":
                languagesList[0] = "Spanish (Cuba)";
                break;
            case "es-DO":
                languagesList[0] = "Spanish (Dominican Republic)";
                break;
            case "es-EC":
                languagesList[0] = "Spanish (Ecuador)";
                break;
            case "es-ES":
                languagesList[0] = "Spanish (Spain)";
                break;
            case "es-GQ":
                languagesList[0] = "Spanish (Equatorial Guinea)";
                break;
            case "es-GT":
                languagesList[0] = "Spanish (Guatemala)";
                break;
            case "es-HN":
                languagesList[0] = "Spanish (Honduras)";
                break;
            case "es-MX":
                languagesList[0] = "Spanish (Mexico)";
                break;
            case "es-NI":
                languagesList[0] = "Spanish (Nicaragua)";
                break;
            case "es-PA":
                languagesList[0] = "Spanish (Panama)";
                break;
            case "es-PE":
                languagesList[0] = "Spanish (Peru)";
                break;
            case "es-PR":
                languagesList[0] = "Spanish (Puerto Rico)";
                break;
            case "es-PY":
                languagesList[0] = "Spanish (Paraguay)";
                break;
            case "es-SV":
                languagesList[0] = "Spanish (El Salvador)";
                break;
            case "es-US":
                languagesList[0] = "Spanish (United States)";
                break;
            case "es-UY":
                languagesList[0] = "Spanish (Uruguay)";
                break;
            case "es-VE":
                languagesList[0] = "Spanish (Venezuela)";
                break;
            case "et-EE":
                languagesList[0] = "Estonian (Estonia)";
                break;
            case "eu-ES":
                languagesList[0] = "Basque";
                break;
            case "fa-IR":
                languagesList[0] = "Persian (Iran)";
                break;
            case "fi-FI":
                languagesList[0] = "Finnish (Finland)";
                break;
            case "fil-PH":
                languagesList[0] = "Filipino (Philippines)";
                break;
            case "fr-BE":
                languagesList[0] = "French (Belgium)";
                break;
            case "fr-CA":
                languagesList[0] = "French (Canada)";
                break;
            case "fr-CH":
                languagesList[0] = "French (Switzerland)";
                break;
            case "fr-FR":
                languagesList[0] = "French (France)";
                break;
            case "ga-IE":
                languagesList[0] = "Irish (Ireland)";
                break;
            case "gl-ES":
                languagesList[0] = "Galician";
                break;
            case "gu-IN":
                languagesList[0] = "Gujarati (India)";
                break;
            case "he-IL":
                languagesList[0] = "Hebrew (Israel)";
                break;
            case "hi-IN":
                languagesList[0] = "Hindi (India)";
                break;
            case "hr-HR":
                languagesList[0] = "Croatian (Croatia)";
                break;
            case "hu-HU":
                languagesList[0] = "Hungarian (Hungary)";
                break;
            case "hy-AM":
                languagesList[0] = "Armenian (Armenia)";
                break;
            case "id-ID":
                languagesList[0] = "Indonesian (Indonesia)";
                break;
            case "is-IS":
                languagesList[0] = "Icelandic (Iceland)";
                break;
            case "it-CH":
                languagesList[0] = "Italian (Switzerland)";
                break;
            case "it-IT":
                languagesList[0] = "Italian (Italy)";
                break;
            case "ja-JP":
                languagesList[0] = "Japanese (Japan)";
                break;
            case "jv-ID":
                languagesList[0] = "Javanese (Latin, Indonesia)";
                break;
            case "ka-GE":
                languagesList[0] = "Georgian (Georgia)";
                break;
            case "kk-KZ":
                languagesList[0] = "Kazakh (Kazakhstan)";
                break;
            case "km-KH":
                languagesList[0] = "Khmer (Cambodia)";
                break;
            case "kn-IN":
                languagesList[0] = "Kannada (India)";
                break;
            case "ko-KR":
                languagesList[0] = "Korean (Korea)";
                break;
            case "lo-LA":
                languagesList[0] = "Lao (Laos)";
                break;
            case "lt-LT":
                languagesList[0] = "Lithuanian (Lithuania)";
                break;
            case "lv-LV":
                languagesList[0] = "Latvian (Latvia)";
                break;
            case "mk-MK":
                languagesList[0] = "Macedonian (North Macedonia)";
                break;
            case "ml-IN":
                languagesList[0] = "Malayalam (India)";
                break;
            case "mn-MN":
                languagesList[0] = "Mongolian (Mongolia)";
                break;
            case "mr-IN":
                languagesList[0] = "Marathi (India)";
                break;
            case "ms-MY":
                languagesList[0] = "Malay (Malaysia)";
                break;
            case "mt-MT":
                languagesList[0] = "Maltese (Malta)";
                break;
            case "my-MM":
                languagesList[0] = "Burmese (Myanmar)";
                break;
            case "nb-NO":
                languagesList[0] = "Norwegian Bokmål (Norway)";
                break;
            case "ne-NP":
                languagesList[0] = "Nepali (Nepal)";
                break;
            case "nl-BE":
                languagesList[0] = "Dutch (Belgium)";
                break;
            case "nl-NL":
                languagesList[0] = "Dutch (Netherlands)";
                break;
            case "pa-IN":
                languagesList[0] = "Punjabi (India)";
                break;
            case "pl-PL":
                languagesList[0] = "Polish (Poland)";
                break;
            case "ps-AF":
                languagesList[0] = "Pashto (Afghanistan)";
                break;
            case "pt-BR":
                languagesList[0] = "Portuguese (Brazil)";
                break;
            case "pt-PT":
                languagesList[0] = "Portuguese (Portugal)";
                break;
            case "ro-RO":
                languagesList[0] = "Romanian (Romania)";
                break;
            case "ru-RU":
                languagesList[0] = "Russian (Russia)";
                break;
            case "si-LK":
                languagesList[0] = "Sinhala (Sri Lanka)";
                break;
            case "sk-SK":
                languagesList[0] = "Slovak (Slovakia)";
                break;
            case "sl-SI":
                languagesList[0] = "Slovenian (Slovenia)";
                break;
            case "so-SO":
                languagesList[0] = "Somali (Somalia)";
                break;
            case "sq-AL":
                languagesList[0] = "Albanian (Albania)";
                break;
            case "sr-Cyrl-RS":
                languagesList[0] = "Serbian (Cyrillic, Serbia)";
                break;
            case "sv-SE":
                languagesList[0] = "Swedish (Sweden)";
                break;
            case "sw-KE":
                languagesList[0] = "Swahili (Kenya)";
                break;
            case "sw-TZ":
                languagesList[0] = "Swahili (Tanzania)";
                break;
            case "ta-IN":
                languagesList[0] = "Tamil (India)";
                break;
            case "te-IN":
                languagesList[0] = "Telugu (India)";
                break;
            case "th-TH":
                languagesList[0] = "Thai (Thailand)";
                break;
            case "tr-TR":
                languagesList[0] = "Turkish (Türkiye)";
                break;
            case "uk-UA":
                languagesList[0] = "Ukrainian (Ukraine)";
                break;
            case "ur-IN":
                languagesList[0] = "Urdu (Pakistan)";
                break;
            case "uz-Latn-UZ":
                languagesList[0] = "Uzbek (Latin, Uzbekistan)";
                break;
            case "vi-VN":
                languagesList[0] = "Vietnamese (Vietnam)";
                break;
            case "wuu-CN":
                languagesList[0] = "Chinese (Wu, Simplified)";
                break;
            case "yue-CN":
                languagesList[0] = "Chinese (Cantonese, Simplified)";
                break;
            case "zh-CN":
                languagesList[0] = "Chinese (Mandarin, Simplified)";
                break;
            case "zh-CN-shandong":
                languagesList[0] = "Chinese (Jilu Mandarin, Simplified)";
                break;
            case "zh-CN-sichuan":
                languagesList[0] = "Chinese (Southwestern Mandarin, Simplified)";
                break;
            case "zh-HK":
                languagesList[0] = "Chinese (Cantonese, Traditional)";
                break;
            case "zh-TW":
                languagesList[0] = "Chinese (Taiwanese Mandarin, Traditional)";
                break;
            case "zu-ZA":
                languagesList[0] = "Zulu (South Africa)";
                break;
            default:
                languagesList[0] = "English (United States)";
                break;
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(SettingActivities.this, NavigationDrawerActivity.class);
        startActivity(intent);
        finish();
    }
}