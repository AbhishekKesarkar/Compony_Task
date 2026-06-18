import React from 'react';

/**
 * Generic sortable table.
 * columns: [{ key, label, sortable }]
 * sortBy / sortDir / onSort are controlled by the parent (server-side sorting)
 */
export default function SortableTable({ columns, data, sortBy, sortDir, onSort, renderRow }) {
  const handleSort = (col) => {
    if (!col.sortable || !onSort) return;
    const newDir = sortBy === col.key && sortDir === 'asc' ? 'desc' : 'asc';
    onSort(col.key, newDir);
  };

  const arrow = (col) => {
    if (sortBy !== col.key) return '';
    return sortDir === 'asc' ? ' \u25B2' : ' \u25BC';
  };

  return (
    <table>
      <thead>
        <tr>
          {columns.map((col) => (
            <th key={col.key} onClick={() => handleSort(col)}>
              {col.label}{col.sortable ? arrow(col) : ''}
            </th>
          ))}
        </tr>
      </thead>
      <tbody>
        {data.length === 0 ? (
          <tr>
            <td colSpan={columns.length} style={{ textAlign: 'center', padding: '20px', color: '#6b7280' }}>
              No records found
            </td>
          </tr>
        ) : (
          data.map((row, idx) => renderRow(row, idx))
        )}
      </tbody>
    </table>
  );
}
