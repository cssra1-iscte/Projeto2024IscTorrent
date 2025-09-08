package gui;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import messages.FileSearchResult;
import messages.SearchResults;
import messages.WordSearchMessage;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class IscTorrentGUI extends JFrame {

	// Elementos da GUI
	private JTextField searchField; // Campo para inserção da pesquisa
	private JButton searchButton; // Botão de pesquisa
	private JList<FileInfo> searchResults; // Lista de resultados da pesquisa
	private DefaultListModel<FileInfo> listModel; // Modelo da lista
	private JButton downloadButton; // Botão para descarregar ficheiro
	private JButton connectButton; // Botão para conectar a outro nó
	private Node node;

	public IscTorrentGUI(Node node) {
		this.node = node;
		// Configurações básicas da janela
		setTitle("IscTorrent - P2P File Sharing");
		setSize(600, 400);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout());

		// Painel superior: Campo de texto e botão de pesquisa
		JPanel topPanel = new JPanel();
		topPanel.setLayout(new FlowLayout());

		searchField = new JTextField(20);
		searchButton = new JButton("Procurar");

		topPanel.add(searchField);
		topPanel.add(searchButton);

		// Painel central: Lista de resultados de pesquisa

		listModel = new DefaultListModel<>();
		searchResults = new JList<>(listModel);
		JScrollPane scrollPane = new JScrollPane(searchResults);

		// Painel lateral: Botões de ações

		JPanel rightPanel = new JPanel();
		rightPanel.setLayout(new GridLayout(2, 1, 10, 10));

		downloadButton = new JButton("Descarregar");
		connectButton = new JButton("Conectar a nó");

		rightPanel.add(downloadButton);
		rightPanel.add(connectButton);

		// Adiciona os painéis à janela principal

		add(topPanel, BorderLayout.NORTH);
		add(scrollPane, BorderLayout.CENTER);
		add(rightPanel, BorderLayout.EAST);

		// Eventos de ação
		

		searchButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				String searchTerm = searchField.getText();
				if (!searchTerm.isEmpty()) {
					listModel.clear();
					WordSearchMessage msg = new WordSearchMessage(searchTerm);
					node.broadcast(msg);
				}
			}
		});

		downloadButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				FileInfo selectedFile = searchResults.getSelectedValue();
				if (selectedFile != null) {
					node.startDownload(selectedFile);
				}
			}
		});

		connectButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				// Abre um diálogo para inserir o endereço e porta do nó
				String address = JOptionPane.showInputDialog("Insira o endereço do nó:");
				String port = JOptionPane.showInputDialog("Insira a porta do nó:");

				if (address != null && port != null) {
					// Lógica de conexão ao nó (para ser implementada)
					JOptionPane.showMessageDialog(null, "Conectando a: " + address + ":" + port);
					node.createActiveConnection(address, Integer.parseInt(port));
				}
			}
		});
		setVisible(true);
	}
	
	//atualiza a lista de resultados de pesquisa (searchResults) na interface gráfica. 
	public synchronized void addResult(SearchResults results) {
		for (FileSearchResult r : results.getResults()) {
			boolean found = false;
			for(Object f : listModel.toArray()) {
				FileInfo info = (FileInfo) f;
				if (info.getHash().equals(r.getHash())){
					info.addConnection(r.getSenderId());
					found = true;
					break;
				}
			
			}
			if (!found) {
				FileInfo info = new FileInfo(r.getName(), r.getFileSize(), r.getHash());
				info.addConnection(r.getSenderId());
				listModel.addElement(info);
			}
		}
		
	}

}
