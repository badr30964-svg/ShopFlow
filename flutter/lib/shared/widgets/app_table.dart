import 'package:flutter/material.dart';

class AppTable extends StatelessWidget {
  const AppTable({super.key, required this.columns, required this.rows});

  final List<String> columns;
  final List<List<Widget>> rows;

  @override
  Widget build(BuildContext context) {
    if (rows.isEmpty) {
      return const SizedBox.shrink();
    }
    return SingleChildScrollView(
      scrollDirection: Axis.horizontal,
      child: DataTable(
        headingRowHeight: 44,
        dataRowMinHeight: 44,
        dataRowMaxHeight: 56,
        columns: columns
            .map((String label) => DataColumn(label: Text(label)))
            .toList(),
        rows: rows
            .map(
              (List<Widget> cells) => DataRow(
                cells: cells.map((Widget cell) => DataCell(cell)).toList(),
              ),
            )
            .toList(),
      ),
    );
  }
}
