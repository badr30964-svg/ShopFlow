import 'package:flutter/material.dart';

class FilterField extends StatelessWidget {
  const FilterField({
    super.key,
    required this.hint,
    required this.onChanged,
    this.controller,
  });

  final String hint;
  final ValueChanged<String> onChanged;
  final TextEditingController? controller;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: 260,
      child: TextField(
        controller: controller,
        onChanged: onChanged,
        decoration: InputDecoration(hintText: hint),
      ),
    );
  }
}
