// Basic Flutter mobile app for Survival Assistant
// Save this as lib/main.dart in a Flutter project

import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;
import 'dart:convert';

void main() {
  runApp(SurvivalAssistantApp());
}

class SurvivalAssistantApp extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Survival Assistant',
      theme: ThemeData(primarySwatch: Colors.green),
      home: SurvivalChatPage(),
    );
  }
}

class SurvivalChatPage extends StatefulWidget {
  @override
  _SurvivalChatPageState createState() => _SurvivalChatPageState();
}

class _SurvivalChatPageState extends State<SurvivalChatPage> {
  final TextEditingController _controller = TextEditingController();
  final List<String> _messages = [];
  bool _isLoading = false;

  // Replace with your computer's IP address
  final String serverUrl = 'http://192.168.1.100:8080';

  Future<void> _sendQuery(String query) async {
    if (query.trim().isEmpty) return;

    setState(() {
      _messages.add('You: $query');
      _isLoading = true;
    });

    try {
      final response = await http.get(
        Uri.parse('$serverUrl/query?text=${Uri.encodeComponent(query)}'),
      );

      if (response.statusCode == 200) {
        setState(() {
          _messages.add('Assistant: ${response.body}');
        });
      } else {
        setState(() {
          _messages.add('Error: ${response.statusCode}');
        });
      }
    } catch (e) {
      setState(() {
        _messages.add('Error: Could not connect to server. Make sure the Java API is running.');
      });
    }

    setState(() {
      _isLoading = false;
    });
    _controller.clear();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text('Survival Assistant'),
        backgroundColor: Colors.green[700],
      ),
      body: Column(
        children: [
          Expanded(
            child: ListView.builder(
              padding: EdgeInsets.all(8),
              itemCount: _messages.length,
              itemBuilder: (context, index) {
                return Card(
                  margin: EdgeInsets.symmetric(vertical: 4),
                  child: Padding(
                    padding: EdgeInsets.all(12),
                    child: Text(_messages[index]),
                  ),
                );
              },
            ),
          ),
          if (_isLoading)
            Padding(
              padding: EdgeInsets.all(8),
              child: CircularProgressIndicator(),
            ),
          Padding(
            padding: EdgeInsets.all(8),
            child: Row(
              children: [
                Expanded(
                  child: TextField(
                    controller: _controller,
                    decoration: InputDecoration(
                      hintText: 'Ask a survival question...',
                      border: OutlineInputBorder(),
                    ),
                    onSubmitted: _sendQuery,
                  ),
                ),
                SizedBox(width: 8),
                ElevatedButton(
                  onPressed: () => _sendQuery(_controller.text),
                  child: Text('Send'),
                  style: ElevatedButton.styleFrom(
                    backgroundColor: Colors.green[700],
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}